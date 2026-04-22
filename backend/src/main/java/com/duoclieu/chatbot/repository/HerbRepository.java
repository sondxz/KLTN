package com.duoclieu.chatbot.repository;

import com.duoclieu.chatbot.entity.Herb;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HerbRepository extends JpaRepository<Herb, Long> {

    Page<Herb> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT h FROM Herb h WHERE " +
            "LOWER(h.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.scientificName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.genus) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.usages) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.indication) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.contraindication) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.partsUsed) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.distribution) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Herb> searchByKeyword(@Param("keyword") String keyword);

    List<Herb> findByNameContainingIgnoreCase(String name);
}
