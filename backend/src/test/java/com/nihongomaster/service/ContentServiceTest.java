package com.nihongomaster.service;

import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.repository.GrammarRepository;
import com.nihongomaster.repository.JlptLevelRepository;
import com.nihongomaster.repository.KanjiRepository;
import com.nihongomaster.repository.VocabularyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {
    @Mock
    private JlptLevelRepository levelRepository;
    @Mock
    private VocabularyRepository vocabularyRepository;
    @Mock
    private KanjiRepository kanjiRepository;
    @Mock
    private GrammarRepository grammarRepository;
    @Mock
    private ProgressService progressService;

    private ContentService contentService;

    @BeforeEach
    void setUp() {
        contentService = new ContentService(
                levelRepository,
                vocabularyRepository,
                kanjiRepository,
                grammarRepository,
                progressService);
    }

    @Test
    void kanjiWithoutFiltersUsesTheDirectPaginatedQuery() {
        Pageable pageable = PageRequest.of(0, 12);
        when(kanjiRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(Collections.emptyList(), pageable, 0));

        assertEquals(0, contentService.kanji(null, null, pageable, "learner@example.com").getTotalElements());

        verify(kanjiRepository).findAll(pageable);
        verify(kanjiRepository, never()).search(null, null, pageable);
    }

    @Test
    void kanjiLevelFilterUsesTheIndexedLevelQueryWhenKeywordIsBlank() {
        Pageable pageable = PageRequest.of(0, 12);
        when(kanjiRepository.findByJlptLevel_Code("N5", pageable))
                .thenReturn(new PageImpl<>(Collections.emptyList(), pageable, 0));

        assertEquals(0, contentService.kanji("n5", "  ", pageable, "learner@example.com").getTotalElements());

        verify(kanjiRepository).findByJlptLevel_Code("N5", pageable);
        verify(kanjiRepository, never()).search("N5", null, pageable);
    }

    @Test
    void vocabularyBatchRejectsAnEmptyImport() {
        assertThrows(AuthValidationException.class,
                () -> contentService.createVocabularyBatch(Collections.emptyList()));
    }
}
