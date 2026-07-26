package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.StoredFile;
import com.example.backend.entity.User;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {

    Optional<StoredFile> findById(Long id);

    Optional<StoredFile> findByFileName(String fileName);

    // NEW
    List<StoredFile> findByOwner(User owner);

}