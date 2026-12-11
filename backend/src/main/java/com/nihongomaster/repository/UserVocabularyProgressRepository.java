package com.nihongomaster.repository;

import com.nihongomaster.entity.UserVocabularyProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserVocabularyProgressRepository extends JpaRepository<UserVocabularyProgress, Long> {
    Optional<UserVocabularyProgress> findByUserIdAndVocabularyId(Long userId, Long vocabularyId);

    List<UserVocabularyProgress> findByUserIdAndVocabularyIdInAndLearnedTrue(Long userId, List<Long> vocabularyIds);

    long countByUserIdAndLearnedTrue(Long userId);

    long countByLearnedTrue();
}
