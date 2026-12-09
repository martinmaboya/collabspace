package com.ajaia.collabdocs.service;

import com.ajaia.collabdocs.dto.DocumentRequest;
import com.ajaia.collabdocs.dto.DocumentResponse;
import com.ajaia.collabdocs.dto.ShareRequest;
import com.ajaia.collabdocs.model.Document;
import com.ajaia.collabdocs.model.DocumentShare;
import com.ajaia.collabdocs.model.User;
import com.ajaia.collabdocs.repository.DocumentRepository;
import com.ajaia.collabdocs.repository.DocumentShareRepository;
import com.ajaia.collabdocs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocumentService {
    
    private final DocumentRepository documentRepository;
    private final DocumentShareRepository shareRepository;
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public List<DocumentResponse> getAllDocuments(Long userId) {
        List<Document> documents = documentRepository.findAllAccessibleByUser(userId);
        return documents.stream()
            .map(doc -> toResponse(doc, userId))
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public DocumentResponse getDocument(Long documentId, Long userId) {
        Document document = documentRepository.findByIdWithShares(documentId)
            .orElseThrow(() -> new RuntimeException("Document not found"));
        
        if (!hasAccess(document, userId)) {
            throw new AccessDeniedException("You don't have access to this document");
        }
        
        return toResponse(document, userId);
    }
    
    @Transactional
    public DocumentResponse createDocument(DocumentRequest request, Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Document document = Document.builder()
            .title(request.getTitle())
            .content(request.getContent() != null ? request.getContent() : "")
            .owner(user)
            .shares(new HashSet<>())
            .build();
        
        document = documentRepository.save(document);
        return toResponse(document, userId);
    }
    
    @Transactional
    public DocumentResponse updateDocument(Long documentId, DocumentRequest request, Long userId) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException("Document not found"));
        
        if (!hasWriteAccess(document, userId)) {
            throw new AccessDeniedException("You don't have write access to this document");
        }
        
        document.setTitle(request.getTitle());
        document.setContent(request.getContent());
        document = documentRepository.save(document);
        
        return toResponse(document, userId);
    }
    
    @Transactional
    public void deleteDocument(Long documentId, Long userId) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException("Document not found"));
        
        if (!document.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("Only the owner can delete this document");
        }
        
        documentRepository.delete(document);
    }
    
    @Transactional
    public DocumentResponse uploadFile(MultipartFile file, Long userId) throws IOException {
        String filename = file.getOriginalFilename();
        String content;
        
        if (filename.endsWith(".txt")) {
            content = new String(file.getBytes(), StandardCharsets.UTF_8);
        } else if (filename.endsWith(".md")) {
            String markdown = new String(file.getBytes(), StandardCharsets.UTF_8);
            Parser parser = Parser.builder().build();
            HtmlRenderer renderer = HtmlRenderer.builder().build();
            content = renderer.render(parser.parse(markdown));
        } else if (filename.endsWith(".docx")) {
            content = extractDocxContent(file);
        } else {
            throw new IllegalArgumentException("Unsupported file type. Please upload .txt, .md, or .docx files.");
        }
        
        String title = filename.substring(0, filename.lastIndexOf('.'));
        
        DocumentRequest request = new DocumentRequest();
        request.setTitle(title);
        request.setContent(content);
        
        return createDocument(request, userId);
    }
    
    @Transactional
    public void shareDocument(Long documentId, ShareRequest request, Long ownerId) {
        System.out.println("=== SHARE DEBUG: Starting shareDocument for document " + documentId + " with " + request.getUserEmail());
        
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException("Document not found"));
        System.out.println("=== SHARE DEBUG: Document found, owner=" + document.getOwner().getId());
        
        if (!document.getOwner().getId().equals(ownerId)) {
            System.out.println("=== SHARE DEBUG: Access denied - requester is not owner");
            throw new AccessDeniedException("Only the owner can share this document");
        }
        
        User targetUser = userRepository.findByEmail(request.getUserEmail())
            .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getUserEmail()));
        System.out.println("=== SHARE DEBUG: Target user found, id=" + targetUser.getId());
        
        boolean alreadyShared = shareRepository.existsByDocumentAndUser(document, targetUser);
        System.out.println("=== SHARE DEBUG: Already shared check=" + alreadyShared);
        
        if (alreadyShared) {
            System.out.println("=== SHARE DEBUG: Document already shared, throwing exception");
            throw new RuntimeException("Document is already shared with this user");
        }
        
        DocumentShare share = DocumentShare.builder()
            .document(document)
            .user(targetUser)
            .permission(DocumentShare.Permission.valueOf(request.getPermission().toUpperCase()))
            .build();
        
        System.out.println("=== SHARE DEBUG: Saving share with permission=" + request.getPermission());
        shareRepository.save(share);
        System.out.println("=== SHARE DEBUG: Share saved successfully");
    }
    
    @Transactional
    public void removeShare(Long documentId, Long targetUserId, Long ownerId) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException("Document not found"));
        
        if (!document.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("Only the owner can remove shares");
        }
        
        User targetUser = userRepository.findById(targetUserId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        shareRepository.deleteByDocumentAndUser(document, targetUser);
    }
    
    private String extractDocxContent(MultipartFile file) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(file.getInputStream())) {
            StringBuilder content = new StringBuilder();
            for (XWPFParagraph paragraph : doc.getParagraphs()) {
                String text = paragraph.getText();
                if (!text.isEmpty()) {
                    content.append("<p>").append(text).append("</p>");
                }
            }
            return content.toString();
        }
    }
    
    private boolean hasAccess(Document document, Long userId) {
        if (document.getOwner().getId().equals(userId)) {
            return true;
        }
        return shareRepository.existsByDocumentAndUser(document, 
            userRepository.findById(userId).orElseThrow());
    }
    
    private boolean hasWriteAccess(Document document, Long userId) {
        if (document.getOwner().getId().equals(userId)) {
            return true;
        }
        
        User user = userRepository.findById(userId).orElseThrow();
        return shareRepository.findByDocumentAndUser(document, user)
            .map(share -> share.getPermission() == DocumentShare.Permission.WRITE)
            .orElse(false);
    }
    
    private DocumentResponse toResponse(Document document, Long currentUserId) {
        List<DocumentResponse.ShareInfo> shares = document.getShares().stream()
            .map(share -> DocumentResponse.ShareInfo.builder()
                .userId(share.getUser().getId())
                .userEmail(share.getUser().getEmail())
                .userName(share.getUser().getName())
                .permission(share.getPermission().name())
                .build())
            .collect(Collectors.toList());
        
        return DocumentResponse.builder()
            .id(document.getId())
            .title(document.getTitle())
            .content(document.getContent())
            .ownerId(document.getOwner().getId())
            .ownerName(document.getOwner().getName())
            .ownerEmail(document.getOwner().getEmail())
            .isOwner(document.getOwner().getId().equals(currentUserId))
            .createdAt(document.getCreatedAt())
            .updatedAt(document.getUpdatedAt())
            .shares(shares)
            .build();
    }
}
