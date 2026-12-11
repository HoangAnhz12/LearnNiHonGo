package com.nihongomaster.repository;

import com.nihongomaster.entity.UserGrammarProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserGrammarProgressRepository extends JpaRepository<UserGrammarProgress, Long> {
    Optional<UserGrammarProgress> findByUserIdAndGrammarId(Long userId, Long grammarId);

    List<UserGrammarProgress> findByUserIdAndGrammarIdInAndLearnedTrue(Long userId, List<Long> grammarIds);

    long countByUserIdAndLearnedTrue(Long userId);

    long countByLearnedTrue();
}
