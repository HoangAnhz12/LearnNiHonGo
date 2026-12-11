package com.nihongomaster.repository;

import com.nihongomaster.entity.Vocabulary;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VocabularyRepository extends JpaRepository<Vocabulary, Long> {
    boolean existsByJlptLevel_Id(Long levelId);

    @Override
    @EntityGraph(attributePaths = "jlptLevel")
    Page<Vocabulary> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "jlptLevel")
    Page<Vocabulary> findByJlptLevel_Code(String code, Pageable pageable);

    @EntityGraph(attributePaths = "jlptLevel")
    @Query("SELECT v FROM Vocabulary v " +
            "WHERE (:level IS NULL OR v.jlptLevel.code = :level) " +
            "AND (:keyword IS NULL OR LOWER(v.kanji) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(v.hiragana) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(v.romaji) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(v.meaningVi) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Vocabulary> search(@Param("level") String level,
                            @Param("keyword") String keyword,
                            Pageable pageable);
}

