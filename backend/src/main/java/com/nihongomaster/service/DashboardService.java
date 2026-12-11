package com.nihongomaster.service;

import com.nihongomaster.dto.response.DashboardResponse;
import com.nihongomaster.mapper.EntityMapper;
import com.nihongomaster.repository.GrammarRepository;
import com.nihongomaster.repository.JlptLevelRepository;
import com.nihongomaster.repository.KanjiRepository;
import com.nihongomaster.repository.VocabularyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final JlptLevelRepository levelRepository;
    private final VocabularyRepository vocabularyRepository;
    private final KanjiRepository kanjiRepository;
    private final GrammarRepository grammarRepository;

    public DashboardService(JlptLevelRepository levelRepository,
                            VocabularyRepository vocabularyRepository,
                            KanjiRepository kanjiRepository,
                            GrammarRepository grammarRepository) {
        this.levelRepository = levelRepository;
        this.vocabularyRepository = vocabularyRepository;
        this.kanjiRepository = kanjiRepository;
        this.grammarRepository = grammarRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        return new DashboardResponse(
                levelRepository.findAll().stream().map(EntityMapper::toLevel).collect(Collectors.toList()),
                vocabularyRepository.count(),
                kanjiRepository.count(),
                grammarRepository.count());
    }
}
