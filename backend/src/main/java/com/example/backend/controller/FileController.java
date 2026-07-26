package com.example.backend.controller;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend.dto.ShareFileRequest;
import com.example.backend.dto.SharedFileResponse;
import com.example.backend.dto.StoredFileResponse;
import com.example.backend.service.FileService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(fileService.uploadFile(file));
    }

    @GetMapping
    public ResponseEntity<List<StoredFileResponse>> getAllFiles() {

        return ResponseEntity.ok(fileService.getAllFiles());
    }

    @GetMapping("/download/{id}")
public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {

    Resource resource = fileService.downloadFile(id);

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + resource.getFilename() + "\"")
            .body(resource);
}

    // ===========================
    // NEW API - Share File
    // ===========================
    @PostMapping("/share")
    public ResponseEntity<String> shareFile(
            @RequestBody ShareFileRequest request) {

        return ResponseEntity.ok(fileService.shareFile(request));
    }

    @GetMapping("/shared")
public ResponseEntity<List<SharedFileResponse>> getSharedFiles() {

    return ResponseEntity.ok(fileService.getSharedFiles());

}
@DeleteMapping("/{id}")
public ResponseEntity<String> deleteFile(
        @PathVariable Long id) {

    return ResponseEntity.ok(
            fileService.deleteFile(id)
    );
}
}