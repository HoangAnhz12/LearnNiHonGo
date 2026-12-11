package com.nihongomaster.repository;

import com.nihongomaster.entity.Grammar;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GrammarRepository extends JpaRepository<Grammar, Long> {
    boolean existsByJlptLevel_Id(Long levelId);

    @Override
    @EntityGraph(attributePaths = "jlptLevel")
    Page<Grammar> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "jlptLevel")
    Page<Grammar> findByJlptLevel_Code(String code, Pageable pageable);

    @EntityGraph(attributePaths = "jlptLevel")
    @Query("SELECT g FROM Grammar g " +
            "WHERE (:level IS NULL OR g.jlptLevel.code = :level) " +
            "AND (:keyword IS NULL OR LOWER(g.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(g.structureText) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(g.meaningVi) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Grammar> search(@Param("level") String level,
                         @Param("keyword") String keyword,
                         Pageable pageable);
}

