package com.example.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareFileRequest {

    private Long fileId;

    private String email;

}
