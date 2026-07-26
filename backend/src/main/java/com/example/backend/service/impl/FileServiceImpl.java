package com.example.backend.service.impl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend.dto.ShareFileRequest;
import com.example.backend.dto.SharedFileResponse;
import com.example.backend.dto.StoredFileResponse;
import com.example.backend.entity.FileShare;
import com.example.backend.entity.StoredFile;
import com.example.backend.entity.User;
import com.example.backend.repository.FileShareRepository;
import com.example.backend.repository.StoredFileRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.AESUtil;
import com.example.backend.security.RSAUtil;
import com.example.backend.service.FileService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final StoredFileRepository storedFileRepository;
    private final UserRepository userRepository;
    private final FileShareRepository fileShareRepository;


    // =========================================================
    // UPLOAD FILE
    // =========================================================

    @Override
    public String uploadFile(MultipartFile file) {

        Path temporaryPlaintextPath = null;

        try {

            // -------------------------------------------------
            // 1. GET CURRENT LOGGED-IN USER
            // -------------------------------------------------

            Authentication authentication =
                    SecurityContextHolder
                            .getContext()
                            .getAuthentication();

            String email = authentication.getName();

            User currentUser =
                    userRepository
                            .findByEmail(email)
                            .orElseThrow(
                                    () -> new RuntimeException(
                                            "User not found"
                                    )
                            );


            // Make sure this user has an RSA key pair
            if (currentUser.getPublicKeyPath() == null ||
                currentUser.getPrivateKeyPath() == null) {

                throw new RuntimeException(
                        "RSA key pair not found for user"
                );
            }


            // -------------------------------------------------
            // 2. CREATE TEMPORARY UPLOAD DIRECTORY
            // -------------------------------------------------

            Path uploadPath =
                    Paths.get("uploads");

            if (!Files.exists(uploadPath)) {

                Files.createDirectories(
                        uploadPath
                );
            }


            // Temporary plaintext file
            temporaryPlaintextPath =
                    uploadPath.resolve(
                            file.getOriginalFilename()
                    );


            Files.copy(
                    file.getInputStream(),
                    temporaryPlaintextPath,
                    StandardCopyOption.REPLACE_EXISTING
            );


            // -------------------------------------------------
            // 3. GENERATE AES-256 KEY
            // -------------------------------------------------

            /*
             * Every uploaded file gets a new AES key.
             */

            SecretKey secretKey =
                    AESUtil.generateKey();


            // -------------------------------------------------
            // 4. CREATE ENCRYPTED DIRECTORY
            // -------------------------------------------------

            Path encryptedPath =
                    Paths.get("encrypted");

            if (!Files.exists(encryptedPath)) {

                Files.createDirectories(
                        encryptedPath
                );
            }


            // -------------------------------------------------
            // 5. ENCRYPT FILE USING AES-256
            // -------------------------------------------------

            String encryptedFile =
                    encryptedPath
                            .resolve(
                                    file.getOriginalFilename()
                                            + ".enc"
                            )
                            .toString();


            AESUtil.encryptFile(
                    temporaryPlaintextPath.toString(),
                    encryptedFile,
                    secretKey
            );


            // -------------------------------------------------
            // 6. DELETE ORIGINAL PLAINTEXT FILE
            // -------------------------------------------------

            Files.deleteIfExists(
                    temporaryPlaintextPath
            );

            temporaryPlaintextPath = null;


            // -------------------------------------------------
            // 7. ENCRYPT AES KEY USING OWNER'S RSA PUBLIC KEY
            // -------------------------------------------------

            String encryptedAESKey =
                    RSAUtil.encryptAESKey(
                            secretKey,
                            currentUser.getPublicKeyPath()
                    );


            // -------------------------------------------------
            // 8. SAVE FILE METADATA
            // -------------------------------------------------

            StoredFile storedFile =
                    StoredFile.builder()

                            .fileName(
                                    file.getOriginalFilename()
                            )

                            .fileType(
                                    file.getContentType()
                            )

                            .fileSize(
                                    file.getSize()
                            )

                            .filePath(
                                    encryptedFile
                            )

                            .encryptedKey(
                                    encryptedAESKey
                            )

                            .uploadedAt(
                                    LocalDateTime.now()
                            )

                            .owner(
                                    currentUser
                            )

                            .build();


            storedFileRepository.save(
                    storedFile
            );


            return "File uploaded and encrypted successfully!";

        } catch (Exception e) {

            e.printStackTrace();

            return "Upload failed: " + e.getMessage();

        } finally {

            /*
             * If something failed before normal plaintext deletion,
             * attempt to remove the temporary plaintext file.
             */

            if (temporaryPlaintextPath != null) {

                try {

                    Files.deleteIfExists(
                            temporaryPlaintextPath
                    );

                } catch (Exception cleanupException) {

                    cleanupException.printStackTrace();
                }
            }
        }
    }


    // =========================================================
    // DOWNLOAD FILE
    // =========================================================

    @Override
    public Resource downloadFile(Long fileId) {

        try {

            // -------------------------------------------------
            // 1. GET CURRENT LOGGED-IN USER
            // -------------------------------------------------

            Authentication authentication =
                    SecurityContextHolder
                            .getContext()
                            .getAuthentication();


            String email =
                    authentication.getName();


            User currentUser =
                    userRepository
                            .findByEmail(email)
                            .orElseThrow(
                                    () -> new RuntimeException(
                                            "User not found"
                                    )
                            );


            // -------------------------------------------------
            // 2. GET STORED FILE
            // -------------------------------------------------

            StoredFile storedFile =
                    storedFileRepository
                            .findById(fileId)
                            .orElseThrow(
                                    () -> new RuntimeException(
                                            "File not found"
                                    )
                            );


            // -------------------------------------------------
            // 3. CHECK WHETHER CURRENT USER OWNS FILE
            // -------------------------------------------------

            boolean isOwner =
                    storedFile
                            .getOwner()
                            .getId()
                            .equals(
                                    currentUser.getId()
                            );


            // -------------------------------------------------
            // 4. CHECK WHETHER FILE IS SHARED WITH USER
            // -------------------------------------------------

            boolean isShared =
                    fileShareRepository
                            .existsByFileAndSharedUser(
                                    storedFile,
                                    currentUser
                            );


            // -------------------------------------------------
            // 5. DENY UNAUTHORIZED USERS
            // -------------------------------------------------

            if (!isOwner && !isShared) {

                throw new RuntimeException(
                        "Access Denied"
                );
            }


            // -------------------------------------------------
            // 6. GET ORIGINAL FILE OWNER
            // -------------------------------------------------

            /*
             * IMPORTANT:
             *
             * We use the FILE OWNER'S private key,
             * not necessarily the current user's private key.
             *
             * This is required for shared files.
             */

            User fileOwner =
                    storedFile.getOwner();


            if (fileOwner.getPrivateKeyPath() == null) {

                throw new RuntimeException(
                        "RSA private key not found for file owner"
                );
            }


            // -------------------------------------------------
            // 7. DECRYPT AES KEY USING OWNER'S PRIVATE RSA KEY
            // -------------------------------------------------

            SecretKey secretKey =
                    RSAUtil.decryptAESKey(
                            storedFile.getEncryptedKey(),
                            fileOwner.getPrivateKeyPath()
                    );


            // -------------------------------------------------
            // 8. CREATE TEMP DIRECTORY
            // -------------------------------------------------

            Path tempFolder =
                    Paths.get("temp");


            if (!Files.exists(tempFolder)) {

                Files.createDirectories(
                        tempFolder
                );
            }


            // -------------------------------------------------
            // 9. CREATE DECRYPTED FILE PATH
            // -------------------------------------------------

            String decryptedPath =
                    tempFolder
                            .resolve(
                                    storedFile.getFileName()
                            )
                            .toString();


            // -------------------------------------------------
            // 10. AES DECRYPT FILE
            // -------------------------------------------------

            AESUtil.decryptFile(
                    storedFile.getFilePath(),
                    decryptedPath,
                    secretKey
            );


            // -------------------------------------------------
            // 11. RETURN DECRYPTED FILE
            // -------------------------------------------------

            Path path =
                    Paths.get(
                            decryptedPath
                    );


            Resource resource =
                    new UrlResource(
                            path.toUri()
                    );


            if (resource.exists() &&
                resource.isReadable()) {

                return resource;
            }


            throw new RuntimeException(
                    "Cannot read decrypted file"
            );


        } catch (Exception e) {

            throw new RuntimeException(
                    e
            );
        }
    }


    // =========================================================
    // GET CURRENT USER'S FILES
    // =========================================================

    @Override
    public List<StoredFileResponse> getAllFiles() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        String email =
                authentication.getName();


        User currentUser =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        return storedFileRepository
                .findByOwner(currentUser)

                .stream()

                .map(file ->

                        StoredFileResponse
                                .builder()

                                .id(
                                        file.getId()
                                )

                                .fileName(
                                        file.getFileName()
                                )

                                .fileType(
                                        file.getFileType()
                                )

                                .fileSize(
                                        file.getFileSize()
                                )

                                .uploadedAt(
                                        file.getUploadedAt()
                                )

                                .build()
                )

                .collect(
                        Collectors.toList()
                );
    }


    // =========================================================
    // SHARE FILE
    // =========================================================

    @Override
    public String shareFile(
            ShareFileRequest request) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        String email =
                authentication.getName();


        // Logged-in user
        User currentUser =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        // Get file
        StoredFile storedFile =
                storedFileRepository
                        .findById(
                                request.getFileId()
                        )
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "File not found"
                                )
                        );


        // -------------------------------------------------
        // ONLY OWNER CAN SHARE
        // -------------------------------------------------

        if (!storedFile
                .getOwner()
                .getId()
                .equals(
                        currentUser.getId()
                )) {

            throw new RuntimeException(
                    "You are not the owner of this file."
            );
        }


        // -------------------------------------------------
        // FIND RECIPIENT
        // -------------------------------------------------

        User sharedUser =
                userRepository
                        .findByEmail(
                                request.getEmail()
                        )
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        // Recipient must be verified
        if (!sharedUser.isVerified()) {

            throw new RuntimeException(
                    "Cannot share with an unverified user."
            );
        }


        // Recipient must be active
        if (!sharedUser.isActive()) {

            throw new RuntimeException(
                    "Cannot share with an inactive user."
            );
        }


        // Cannot share with yourself
        if (sharedUser
                .getId()
                .equals(
                        currentUser.getId()
                )) {

            return "You already own this file.";
        }


        // -------------------------------------------------
        // CHECK WHETHER ALREADY SHARED
        // -------------------------------------------------

        if (fileShareRepository
                .findByFileAndSharedUser(
                        storedFile,
                        sharedUser
                )
                .isPresent()) {

            return "File is already shared with this user.";
        }


        // -------------------------------------------------
        // CREATE SHARE RECORD
        // -------------------------------------------------

        FileShare fileShare =
                FileShare.builder()

                        .file(
                                storedFile
                        )

                        .sharedUser(
                                sharedUser
                        )

                        .sharedAt(
                                LocalDateTime.now()
                        )

                        .build();


        fileShareRepository.save(
                fileShare
        );


        return "File shared successfully.";
    }


    // =========================================================
    // GET FILES SHARED WITH CURRENT USER
    // =========================================================

    @Override
    public List<SharedFileResponse> getSharedFiles() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        String email =
                authentication.getName();


        User currentUser =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        return fileShareRepository
                .findBySharedUser(
                        currentUser
                )

                .stream()

                .map(share ->

                        SharedFileResponse
                                .builder()

                                .id(
                                        share
                                                .getFile()
                                                .getId()
                                )

                                .fileName(
                                        share
                                                .getFile()
                                                .getFileName()
                                )

                                .fileType(
                                        share
                                                .getFile()
                                                .getFileType()
                                )

                                .fileSize(
                                        share
                                                .getFile()
                                                .getFileSize()
                                )

                                .ownerEmail(
                                        share
                                                .getFile()
                                                .getOwner()
                                                .getEmail()
                                )

                                .sharedAt(
                                        share.getSharedAt()
                                )

                                .build()
                )

                .toList();
    }
    @Override
@org.springframework.transaction.annotation.Transactional
public String deleteFile(Long fileId) {

    try {

        // ==========================================
        // 1. GET CURRENT LOGGED-IN USER
        // ==========================================

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email =
                authentication.getName();

        User currentUser =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        // ==========================================
        // 2. FIND FILE
        // ==========================================

        StoredFile storedFile =
                storedFileRepository
                        .findById(fileId)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "File not found"
                                )
                        );


        // ==========================================
        // 3. CHECK OWNERSHIP
        // ==========================================

        if (!storedFile
                .getOwner()
                .getId()
                .equals(currentUser.getId())) {

            throw new RuntimeException(
                    "Access Denied. Only the file owner can delete this file."
            );
        }


        // ==========================================
        // 4. DELETE SHARE RECORDS
        // ==========================================

        fileShareRepository.deleteByFile(
                storedFile
        );


        // ==========================================
        // 5. DELETE ENCRYPTED FILE FROM DISK
        // ==========================================

        Path encryptedFilePath =
                Paths.get(
                        storedFile.getFilePath()
                );

        Files.deleteIfExists(
                encryptedFilePath
        );


        // ==========================================
        // 6. DELETE TEMP COPY IF PRESENT
        // ==========================================

        Path tempFile =
                Paths.get(
                        "temp",
                        storedFile.getFileName()
                );

        Files.deleteIfExists(
                tempFile
        );


        // ==========================================
        // 7. DELETE DATABASE METADATA
        // ==========================================

        storedFileRepository.delete(
                storedFile
        );


        return "File deleted successfully.";

    } catch (Exception e) {

        throw new RuntimeException(
                e.getMessage(),
                e
        );
    }
}
}