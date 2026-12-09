package com.ajaia.collabdocs.controller;

import com.ajaia.collabdocs.dto.DocumentRequest;
import com.ajaia.collabdocs.dto.DocumentResponse;
import com.ajaia.collabdocs.dto.ShareRequest;
import com.ajaia.collabdocs.security.UserPrincipal;
import com.ajaia.collabdocs.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {
    
    private final DocumentService documentService;
    
    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAllDocuments(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(documentService.getAllDocuments(currentUser.getId()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocument(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(documentService.getDocument(id, currentUser.getId()));
    }
    
    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            @Valid @RequestBody DocumentRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(documentService.createDocument(request, currentUser.getId()));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable Long id,
            @Valid @RequestBody DocumentRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(documentService.updateDocument(id, request, currentUser.getId()));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        documentService.deleteDocument(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/upload")
    public ResponseEntity<DocumentResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal currentUser) throws IOException {
        return ResponseEntity.ok(documentService.uploadFile(file, currentUser.getId()));
    }
    
    @PostMapping("/{id}/share")
    public ResponseEntity<Void> shareDocument(
            @PathVariable Long id,
            @Valid @RequestBody ShareRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        documentService.shareDocument(id, request, currentUser.getId());
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}/share/{userId}")
    public ResponseEntity<Void> removeShare(
            @PathVariable Long id,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        documentService.removeShare(id, userId, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
