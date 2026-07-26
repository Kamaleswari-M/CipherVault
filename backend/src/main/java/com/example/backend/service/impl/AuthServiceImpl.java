package com.example.backend.service.impl;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.backend.dto.ForgotPasswordRequest;
import com.example.backend.dto.LoginRequest;
import com.example.backend.dto.RegisterRequest;
import com.example.backend.dto.ResetPasswordRequest;
import com.example.backend.dto.VerifyOtpRequest;
import com.example.backend.entity.Otp;
import com.example.backend.entity.OtpPurpose;
import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.repository.OtpRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtService;
import com.example.backend.security.RSAUtil;
import com.example.backend.service.AuthService;
import com.example.backend.service.EmailService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;

    // Cryptographically secure random generator for OTP
    private final SecureRandom secureRandom = new SecureRandom();


    // =========================================================
    // REGISTER USER
    // =========================================================

    @Override
    public String register(RegisterRequest request) {

        // Check whether email is already registered
        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already exists";
        }


        // Create user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .role(Role.USER)
                .verified(false)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();


        // Save user first so database generates the user ID
        User savedUser = userRepository.save(user);


        // =====================================================
        // GENERATE UNIQUE RSA-4096 KEY PAIR FOR THIS USER
        // =====================================================

        try {

            /*
             * Example:
             *
             * User ID = 5
             *
             * keys/user_5/public.key
             * keys/user_5/private.key
             */

            String[] keyPaths =
                    RSAUtil.generateKeyPair(
                            savedUser.getId()
                    );


            // Store public key path
            savedUser.setPublicKeyPath(
                    keyPaths[0]
            );


            // Store private key path
            savedUser.setPrivateKeyPath(
                    keyPaths[1]
            );


            // Update user record with RSA key locations
            savedUser.setUpdatedAt(
                    LocalDateTime.now()
            );


            userRepository.save(savedUser);


        } catch (Exception e) {

            /*
             * RSA key generation is essential.
             *
             * If it fails, registration should not continue
             * to OTP generation.
             */

            throw new RuntimeException(
                    "Failed to generate RSA-4096 key pair for user",
                    e
            );
        }


        // =====================================================
        // GENERATE REGISTRATION OTP
        // =====================================================

        String otpValue =
                String.format(
                        "%06d",
                        secureRandom.nextInt(1000000)
                );


        Otp otp = Otp.builder()
                .otp(otpValue)
                .user(savedUser)
                .purpose(OtpPurpose.REGISTRATION)
                .expiresAt(
                        LocalDateTime.now()
                                .plusMinutes(5)
                )
                .verified(false)
                .build();


        otpRepository.save(otp);


        // Send registration OTP through email
        emailService.sendOtp(
                savedUser.getEmail(),
                otpValue
        );


        return "Registration successful. OTP has been sent to your email.";
    }


    // =========================================================
    // VERIFY REGISTRATION OTP
    // =========================================================

    @Override
    public String verifyOtp(
            VerifyOtpRequest request) {

        User user =
                userRepository
                        .findByEmail(
                                request.getEmail()
                        )
                        .orElse(null);


        if (user == null) {
            return "User not found";
        }


        /*
         * Only retrieve REGISTRATION OTP.
         *
         * Password-reset OTP must not be accepted here.
         */
        Otp otp =
                otpRepository
                        .findTopByUserAndPurposeOrderByExpiresAtDesc(
                                user,
                                OtpPurpose.REGISTRATION
                        )
                        .orElse(null);


        if (otp == null) {
            return "OTP not found";
        }


        // Check OTP value
        if (!otp.getOtp()
                .equals(request.getOtp())) {

            return "Invalid OTP";
        }


        // Check OTP expiration
        if (otp.getExpiresAt()
                .isBefore(LocalDateTime.now())) {

            return "OTP has expired";
        }


        // Mark OTP as verified
        otp.setVerified(true);

        otpRepository.save(otp);


        // Activate verified status for user
        user.setVerified(true);

        user.setUpdatedAt(
                LocalDateTime.now()
        );

        userRepository.save(user);


        return "Email verified successfully";
    }


    // =========================================================
    // LOGIN
    // =========================================================

    @Override
    public String login(
            LoginRequest request) {

        User user =
                userRepository
                        .findByEmail(
                                request.getEmail()
                        )
                        .orElse(null);


        // User doesn't exist
        if (user == null) {
            return "User not found";
        }


        // Compare entered password with BCrypt hash
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            return "Invalid password";
        }


        // Registration OTP must be verified
        if (!user.isVerified()) {

            return "Please verify your email first";
        }


        // Account must be active
        if (!user.isActive()) {

            return "Account is inactive";
        }


        // Generate JWT after successful authentication
        return jwtService.generateToken(
                user.getEmail()
        );
    }


    // =========================================================
    // FORGOT PASSWORD
    // =========================================================

    @Override
    public String forgotPassword(
            ForgotPasswordRequest request) {

        User user =
                userRepository
                        .findByEmail(
                                request.getEmail()
                        )
                        .orElse(null);


        if (user == null) {
            return "User not found";
        }


        if (!user.isVerified()) {

            return "Email is not verified";
        }


        if (!user.isActive()) {

            return "Account is inactive";
        }


        // Generate secure 6-digit reset OTP
        String otpValue =
                String.format(
                        "%06d",
                        secureRandom.nextInt(1000000)
                );


        // Store password-reset OTP
        Otp otp = Otp.builder()
                .otp(otpValue)
                .user(user)
                .purpose(
                        OtpPurpose.PASSWORD_RESET
                )
                .expiresAt(
                        LocalDateTime.now()
                                .plusMinutes(5)
                )
                .verified(false)
                .build();


        otpRepository.save(otp);


        // Send password-reset OTP through email
        emailService.sendOtp(
                user.getEmail(),
                otpValue
        );


        return "Password reset OTP has been sent to your email.";
    }


    // =========================================================
    // RESET PASSWORD
    // =========================================================

    @Override
    public String resetPassword(
            ResetPasswordRequest request) {

        User user =
                userRepository
                        .findByEmail(
                                request.getEmail()
                        )
                        .orElse(null);


        if (user == null) {

            return "User not found";
        }


        /*
         * Retrieve only the latest PASSWORD_RESET OTP.
         */
        Otp otp =
                otpRepository
                        .findTopByUserAndPurposeOrderByExpiresAtDesc(
                                user,
                                OtpPurpose.PASSWORD_RESET
                        )
                        .orElse(null);


        if (otp == null) {

            return "Password reset OTP not found";
        }


        // Prevent OTP reuse
        if (otp.isVerified()) {

            return "OTP has already been used";
        }


        // Check OTP value
        if (!otp.getOtp()
                .equals(request.getOtp())) {

            return "Invalid OTP";
        }


        // Check OTP expiration
        if (otp.getExpiresAt()
                .isBefore(LocalDateTime.now())) {

            return "OTP has expired";
        }


        // BCrypt hash the new password
        String encodedPassword =
                passwordEncoder.encode(
                        request.getNewPassword()
                );


        // Replace old password hash
        user.setPassword(
                encodedPassword
        );


        user.setUpdatedAt(
                LocalDateTime.now()
        );


        userRepository.save(user);


        // Mark OTP as consumed
        otp.setVerified(true);

        otpRepository.save(otp);


        return "Password reset successfully";
    }
}