package com.ajaia.collabdocs.repository;

import com.ajaia.collabdocs.model.Document;
import com.ajaia.collabdocs.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByOwner(User owner);
    
    @Query("SELECT d FROM Document d WHERE d.owner.id = :userId OR " +
           "EXISTS (SELECT s FROM DocumentShare s WHERE s.document = d AND s.user.id = :userId)")
    List<Document> findAllAccessibleByUser(@Param("userId") Long userId);
    
    @Query("SELECT d FROM Document d LEFT JOIN FETCH d.shares WHERE d.id = :id")
    Optional<Document> findByIdWithShares(@Param("id") Long id);
}
