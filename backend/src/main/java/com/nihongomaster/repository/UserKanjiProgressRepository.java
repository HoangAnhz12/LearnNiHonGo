package com.nihongomaster.repository;

import com.nihongomaster.entity.UserKanjiProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserKanjiProgressRepository extends JpaRepository<UserKanjiProgress, Long> {
    Optional<UserKanjiProgress> findByUserIdAndKanjiId(Long userId, Long kanjiId);

    List<UserKanjiProgress> findByUserIdAndKanjiIdInAndLearnedTrue(Long userId, List<Long> kanjiIds);

    long countByUserIdAndLearnedTrue(Long userId);

    long countByLearnedTrue();
}
