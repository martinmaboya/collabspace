package com.ajaia.collabdocs.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShareRequest {
    @NotBlank
    @Email
    private String userEmail;
    
    @NotNull
    private String permission; // READ or WRITE
}
