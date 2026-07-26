package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.FileShare;
import com.example.backend.entity.StoredFile;
import com.example.backend.entity.User;

public interface FileShareRepository extends JpaRepository<FileShare, Long> {

    Optional<FileShare> findByFileAndSharedUser(
            StoredFile file,
            User sharedUser
    );

    List<FileShare> findBySharedUser(
            User sharedUser
    );

    boolean existsByFileAndSharedUser(
            StoredFile file,
            User sharedUser
    );

    // Delete all sharing records associated with a file
    void deleteByFile(
            StoredFile file
    );
}