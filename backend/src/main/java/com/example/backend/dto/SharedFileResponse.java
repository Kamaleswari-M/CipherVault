package com.example.backend.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SharedFileResponse {

    private Long id;

    private String fileName;

    private String fileType;

    private Long fileSize;

    private String ownerEmail;

    private LocalDateTime sharedAt;

}