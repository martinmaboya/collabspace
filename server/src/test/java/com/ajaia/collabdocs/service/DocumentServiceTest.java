package com.ajaia.collabdocs.service;

import com.ajaia.collabdocs.dto.DocumentRequest;
import com.ajaia.collabdocs.dto.DocumentResponse;
import com.ajaia.collabdocs.model.Document;
import com.ajaia.collabdocs.model.User;
import com.ajaia.collabdocs.repository.DocumentRepository;
import com.ajaia.collabdocs.repository.DocumentShareRepository;
import com.ajaia.collabdocs.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {
    
    @Mock
    private DocumentRepository documentRepository;
    
    @Mock
    private DocumentShareRepository shareRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private DocumentService documentService;
    
    private User testUser;
    private Document testDocument;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L)
            .email("test@test.com")
            .name("Test User")
            .password("password")
            .build();
        
        testDocument = Document.builder()
            .id(1L)
            .title("Test Document")
            .content("<p>Test content</p>")
            .owner(testUser)
            .shares(new HashSet<>())
            .build();
    }
    
    @Test
    void createDocument_ShouldCreateSuccessfully() {
        // Arrange
        DocumentRequest request = new DocumentRequest();
        request.setTitle("New Document");
        request.setContent("<p>New content</p>");
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(documentRepository.save(any(Document.class))).thenReturn(testDocument);
        
        // Act
        DocumentResponse response = documentService.createDocument(request, 1L);
        
        // Assert
        assertNotNull(response);
        assertEquals("Test Document", response.getTitle());
        assertEquals(1L, response.getOwnerId());
        verify(documentRepository, times(1)).save(any(Document.class));
    }
    
    @Test
    void getDocument_WithValidAccess_ShouldReturnDocument() {
        // Arrange
        when(documentRepository.findByIdWithShares(1L)).thenReturn(Optional.of(testDocument));
        
        // Act
        DocumentResponse response = documentService.getDocument(1L, 1L);
        
        // Assert
        assertNotNull(response);
        assertEquals("Test Document", response.getTitle());
        assertTrue(response.isOwner());
    }
    
    @Test
    void deleteDocument_AsOwner_ShouldDeleteSuccessfully() {
        // Arrange
        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));
        
        // Act
        documentService.deleteDocument(1L, 1L);
        
        // Assert
        verify(documentRepository, times(1)).delete(testDocument);
    }
}
