package com.ajaia.collabdocs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private String title;
    private String content;
    private Long ownerId;
    private String ownerName;
    private String ownerEmail;
    @JsonProperty("isOwner")
    private boolean isOwner;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ShareInfo> shares;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShareInfo {
        private Long userId;
        private String userEmail;
        private String userName;
        private String permission;
    }
}
