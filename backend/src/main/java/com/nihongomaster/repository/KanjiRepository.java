package com.nihongomaster.repository;

import com.nihongomaster.entity.Kanji;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KanjiRepository extends JpaRepository<Kanji, Long> {
    boolean existsByJlptLevel_Id(Long levelId);

    @Override
    @EntityGraph(attributePaths = "jlptLevel")
    Page<Kanji> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "jlptLevel")
    Page<Kanji> findByJlptLevel_Code(String code, Pageable pageable);

    @EntityGraph(attributePaths = "jlptLevel")
    @Query("SELECT k FROM Kanji k " +
            "WHERE (:level IS NULL OR k.jlptLevel.code = :level) " +
            "AND (:keyword IS NULL OR LOWER(k.character) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(k.meaningVi) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Kanji> search(@Param("level") String level,
                       @Param("keyword") String keyword,
                       Pageable pageable);
}

