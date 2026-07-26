package com.example.backend.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend.dto.ShareFileRequest;
import com.example.backend.dto.SharedFileResponse;
import com.example.backend.dto.StoredFileResponse;

public interface FileService {

    String uploadFile(MultipartFile file);

    Resource downloadFile(Long fileId);

    List<StoredFileResponse> getAllFiles();

    String shareFile(ShareFileRequest request);

    List<SharedFileResponse> getSharedFiles();

    // DELETE FILE
    String deleteFile(Long fileId);
}