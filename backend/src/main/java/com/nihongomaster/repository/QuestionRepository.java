package com.nihongomaster.repository;

import com.nihongomaster.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuiz_IdOrderByIdAsc(Long quizId);

    long countByQuiz_Id(Long quizId);
}
