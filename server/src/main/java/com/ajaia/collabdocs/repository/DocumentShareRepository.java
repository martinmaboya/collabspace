package com.ajaia.collabdocs.repository;

import com.ajaia.collabdocs.model.Document;
import com.ajaia.collabdocs.model.DocumentShare;
import com.ajaia.collabdocs.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentShareRepository extends JpaRepository<DocumentShare, Long> {
    List<DocumentShare> findByDocument(Document document);
    List<DocumentShare> findByUser(User user);
    Optional<DocumentShare> findByDocumentAndUser(Document document, User user);
    boolean existsByDocumentAndUser(Document document, User user);
    void deleteByDocumentAndUser(Document document, User user);
}
