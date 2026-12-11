package com.nihongomaster.repository;

import com.nihongomaster.entity.JlptLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JlptLevelRepository extends JpaRepository<JlptLevel, Long> {
    Optional<JlptLevel> findByCode(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
}

