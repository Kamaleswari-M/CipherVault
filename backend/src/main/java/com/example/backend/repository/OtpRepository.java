package com.example.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.Otp;
import com.example.backend.entity.OtpPurpose;
import com.example.backend.entity.User;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    Optional<Otp> findTopByUserAndPurposeOrderByExpiresAtDesc(
            User user,
            OtpPurpose purpose
    );
}