package com.nihongomaster.repository;

import com.nihongomaster.entity.Quiz;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    @EntityGraph(attributePaths = "jlptLevel")
    List<Quiz> findAllByOrderByIdDesc();

    boolean existsByJlptLevel_Id(Long levelId);

    @Query(value = "SELECT COUNT(*) > 0 FROM quiz_results WHERE quiz_id = :quizId", nativeQuery = true)
    boolean hasResults(@Param("quizId") Long quizId);
}
