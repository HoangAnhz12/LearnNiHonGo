package com.nihongomaster.service;

import com.nihongomaster.entity.UserKanjiProgress;
import com.nihongomaster.repository.GrammarRepository;
import com.nihongomaster.repository.KanjiRepository;
import com.nihongomaster.repository.UserGrammarProgressRepository;
import com.nihongomaster.repository.UserKanjiProgressRepository;
import com.nihongomaster.repository.UserRepository;
import com.nihongomaster.repository.UserVocabularyProgressRepository;
import com.nihongomaster.repository.VocabularyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private VocabularyRepository vocabularyRepository;
    @Mock
    private KanjiRepository kanjiRepository;
    @Mock
    private GrammarRepository grammarRepository;
    @Mock
    private UserVocabularyProgressRepository vocabularyProgressRepository;
    @Mock
    private UserKanjiProgressRepository kanjiProgressRepository;
    @Mock
    private UserGrammarProgressRepository grammarProgressRepository;

    private ProgressService progressService;

    @BeforeEach
    void setUp() {
        progressService = new ProgressService(userRepository, vocabularyRepository, kanjiRepository,
                grammarRepository, vocabularyProgressRepository, kanjiProgressRepository,
                grammarProgressRepository);
    }

    @Test
    void recordsProgressForTheAuthenticatedUser() {
        when(userRepository.findUserIdByEmail("learner@example.com")).thenReturn(Optional.of(41L));
        when(kanjiRepository.existsById(9L)).thenReturn(true);
        when(kanjiProgressRepository.findByUserIdAndKanjiId(41L, 9L)).thenReturn(Optional.empty());
        when(kanjiProgressRepository.save(any(UserKanjiProgress.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertTrue(progressService.setLearned("learner@example.com", "kanji", 9L, true));

        ArgumentCaptor<UserKanjiProgress> progressCaptor = ArgumentCaptor.forClass(UserKanjiProgress.class);
        verify(kanjiProgressRepository).save(progressCaptor.capture());
        assertEquals(41L, ReflectionTestUtils.getField(progressCaptor.getValue(), "userId"));
        assertEquals(9L, progressCaptor.getValue().getKanjiId());
        assertTrue(progressCaptor.getValue().isLearned());
    }
}
