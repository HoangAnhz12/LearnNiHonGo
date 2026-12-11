package com.nihongomaster.service;

import com.nihongomaster.dto.response.ProgressSummaryResponse;
import com.nihongomaster.entity.UserGrammarProgress;
import com.nihongomaster.entity.UserKanjiProgress;
import com.nihongomaster.entity.UserVocabularyProgress;
import com.nihongomaster.exception.InvalidProgressTypeException;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.repository.GrammarRepository;
import com.nihongomaster.repository.KanjiRepository;
import com.nihongomaster.repository.UserGrammarProgressRepository;
import com.nihongomaster.repository.UserKanjiProgressRepository;
import com.nihongomaster.repository.UserRepository;
import com.nihongomaster.repository.UserVocabularyProgressRepository;
import com.nihongomaster.repository.VocabularyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProgressService {
    private final UserRepository userRepository;
    private final VocabularyRepository vocabularyRepository;
    private final KanjiRepository kanjiRepository;
    private final GrammarRepository grammarRepository;
    private final UserVocabularyProgressRepository vocabularyProgressRepository;
    private final UserKanjiProgressRepository kanjiProgressRepository;
    private final UserGrammarProgressRepository grammarProgressRepository;

    public ProgressService(UserRepository userRepository,
                           VocabularyRepository vocabularyRepository,
                           KanjiRepository kanjiRepository,
                           GrammarRepository grammarRepository,
                           UserVocabularyProgressRepository vocabularyProgressRepository,
                           UserKanjiProgressRepository kanjiProgressRepository,
                           UserGrammarProgressRepository grammarProgressRepository) {
        this.userRepository = userRepository;
        this.vocabularyRepository = vocabularyRepository;
        this.kanjiRepository = kanjiRepository;
        this.grammarRepository = grammarRepository;
        this.vocabularyProgressRepository = vocabularyProgressRepository;
        this.kanjiProgressRepository = kanjiProgressRepository;
        this.grammarProgressRepository = grammarProgressRepository;
    }

    @Transactional(readOnly = true)
    public ProgressSummaryResponse summary(String email) {
        Long userId = findUserId(email);
        return new ProgressSummaryResponse(
                new ProgressSummaryResponse.Category(
                        vocabularyProgressRepository.countByUserIdAndLearnedTrue(userId),
                        vocabularyRepository.count()),
                new ProgressSummaryResponse.Category(
                        kanjiProgressRepository.countByUserIdAndLearnedTrue(userId),
                        kanjiRepository.count()),
                new ProgressSummaryResponse.Category(
                        grammarProgressRepository.countByUserIdAndLearnedTrue(userId),
                        grammarRepository.count()));
    }

    @Transactional(readOnly = true)
    public Set<Long> learnedIds(String email, String type, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }
        Long userId = findUserId(email);
        switch (parseType(type)) {
            case VOCABULARY:
                return vocabularyProgressRepository
                        .findByUserIdAndVocabularyIdInAndLearnedTrue(userId, ids).stream()
                        .map(UserVocabularyProgress::getVocabularyId).collect(Collectors.toSet());
            case KANJI:
                return kanjiProgressRepository
                        .findByUserIdAndKanjiIdInAndLearnedTrue(userId, ids).stream()
                        .map(UserKanjiProgress::getKanjiId).collect(Collectors.toSet());
            case GRAMMAR:
                return grammarProgressRepository
                        .findByUserIdAndGrammarIdInAndLearnedTrue(userId, ids).stream()
                        .map(UserGrammarProgress::getGrammarId).collect(Collectors.toSet());
            default:
                throw new InvalidProgressTypeException();
        }
    }

    @Transactional
    public boolean setLearned(String email, String type, Long contentId, boolean learned) {
        Long userId = findUserId(email);
        switch (parseType(type)) {
            case VOCABULARY:
                if (!vocabularyRepository.existsById(contentId)) {
                    throw new ResourceNotFoundException("Không tìm thấy từ vựng");
                }
                UserVocabularyProgress vocabulary = vocabularyProgressRepository
                        .findByUserIdAndVocabularyId(userId, contentId)
                        .orElseGet(() -> new UserVocabularyProgress(userId, contentId));
                update(vocabulary, learned);
                vocabularyProgressRepository.save(vocabulary);
                return learned;
            case KANJI:
                if (!kanjiRepository.existsById(contentId)) {
                    throw new ResourceNotFoundException("Không tìm thấy Kanji");
                }
                UserKanjiProgress kanji = kanjiProgressRepository
                        .findByUserIdAndKanjiId(userId, contentId)
                        .orElseGet(() -> new UserKanjiProgress(userId, contentId));
                update(kanji, learned);
                kanjiProgressRepository.save(kanji);
                return learned;
            case GRAMMAR:
                if (!grammarRepository.existsById(contentId)) {
                    throw new ResourceNotFoundException("Không tìm thấy ngữ pháp");
                }
                UserGrammarProgress grammar = grammarProgressRepository
                        .findByUserIdAndGrammarId(userId, contentId)
                        .orElseGet(() -> new UserGrammarProgress(userId, contentId));
                update(grammar, learned);
                grammarProgressRepository.save(grammar);
                return learned;
            default:
                throw new InvalidProgressTypeException();
        }
    }

    private void update(UserVocabularyProgress progress, boolean learned) {
        if (learned) {
            progress.markLearned();
        } else {
            progress.setLearned(false);
        }
    }

    private void update(UserKanjiProgress progress, boolean learned) {
        if (learned) {
            progress.markLearned();
        } else {
            progress.setLearned(false);
        }
    }

    private void update(UserGrammarProgress progress, boolean learned) {
        if (learned) {
            progress.markLearned();
        } else {
            progress.setLearned(false);
        }
    }

    private Long findUserId(String email) {
        return userRepository.findUserIdByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
    }

    private ProgressType parseType(String type) {
        switch (type.toLowerCase(Locale.ROOT)) {
            case "vocabulary":
                return ProgressType.VOCABULARY;
            case "kanji":
                return ProgressType.KANJI;
            case "grammar":
                return ProgressType.GRAMMAR;
            default:
                throw new InvalidProgressTypeException();
        }
    }

    private enum ProgressType {
        VOCABULARY,
        KANJI,
        GRAMMAR
    }
}
