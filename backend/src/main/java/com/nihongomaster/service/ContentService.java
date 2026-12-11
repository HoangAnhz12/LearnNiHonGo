package com.nihongomaster.service;

import com.nihongomaster.dto.request.GrammarRequest;
import com.nihongomaster.dto.request.KanjiRequest;
import com.nihongomaster.dto.request.VocabularyRequest;
import com.nihongomaster.dto.response.*;
import com.nihongomaster.entity.*;
import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.mapper.EntityMapper;
import com.nihongomaster.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ContentService {
    private static final int MAX_BULK_ITEMS = 500;

    private final JlptLevelRepository levelRepository;
    private final VocabularyRepository vocabularyRepository;
    private final KanjiRepository kanjiRepository;
    private final GrammarRepository grammarRepository;
    private final ProgressService progressService;

    public ContentService(JlptLevelRepository levelRepository,
                          VocabularyRepository vocabularyRepository,
                          KanjiRepository kanjiRepository,
                          GrammarRepository grammarRepository,
                          ProgressService progressService) {
        this.levelRepository = levelRepository;
        this.vocabularyRepository = vocabularyRepository;
        this.kanjiRepository = kanjiRepository;
        this.grammarRepository = grammarRepository;
        this.progressService = progressService;
    }

    public List<JlptLevelResponse> levels() {
        return levelRepository.findAll().stream().map(EntityMapper::toLevel).collect(Collectors.toList());
    }

    public PageResponse<VocabularyResponse> vocabulary(String level, String keyword, Pageable pageable,
                                                        String email) {
        String normalizedLevel = StringUtils.hasText(level) ? level.toUpperCase() : null;
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        Page<Vocabulary> items = normalizedKeyword == null
                ? (normalizedLevel == null
                    ? vocabularyRepository.findAll(pageable)
                    : vocabularyRepository.findByJlptLevel_Code(normalizedLevel, pageable))
                : vocabularyRepository.search(normalizedLevel, normalizedKeyword, pageable);
        Set<Long> learnedIds = progressService.learnedIds(email, "vocabulary", items.getContent().stream()
                .map(Vocabulary::getId).collect(Collectors.toList()));
        Page<VocabularyResponse> page = items.map(item ->
                EntityMapper.toVocabulary(item, learnedIds.contains(item.getId())));
        return PageResponse.from(page);
    }

    public VocabularyResponse vocabularyById(Long id, String email) {
        Vocabulary item = vocabularyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy từ vựng"));
        boolean learned = progressService.learnedIds(email, "vocabulary", Collections.singletonList(id))
                .contains(id);
        return EntityMapper.toVocabulary(item, learned);
    }

    @Transactional
    public VocabularyResponse createVocabulary(VocabularyRequest request) {
        JlptLevel level = levelRepository.findById(request.getJlptLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        Vocabulary entity = new Vocabulary();
        applyVocabulary(entity, level, request);
        return EntityMapper.toVocabulary(vocabularyRepository.save(entity));
    }

    @Transactional
    public List<VocabularyResponse> createVocabularyBatch(List<VocabularyRequest> requests) {
        validateBatch(requests);
        Map<Long, JlptLevel> levels = findLevels(requests.stream()
                .map(VocabularyRequest::getJlptLevelId)
                .collect(Collectors.toList()));
        List<Vocabulary> entities = new ArrayList<>(requests.size());
        for (VocabularyRequest request : requests) {
            Vocabulary entity = new Vocabulary();
            applyVocabulary(entity, requireLevel(levels, request.getJlptLevelId()), request);
            entities.add(entity);
        }
        return vocabularyRepository.saveAll(entities).stream()
                .map(EntityMapper::toVocabulary)
                .collect(Collectors.toList());
    }

    @Transactional
    public VocabularyResponse updateVocabulary(Long id, VocabularyRequest request) {
        Vocabulary entity = vocabularyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy từ vựng"));
        JlptLevel level = levelRepository.findById(request.getJlptLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        applyVocabulary(entity, level, request);
        return EntityMapper.toVocabulary(vocabularyRepository.save(entity));
    }

    @Transactional
    public void deleteVocabulary(Long id) {
        if (!vocabularyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy từ vựng");
        }
        vocabularyRepository.deleteById(id);
    }

    public PageResponse<KanjiResponse> kanji(String level, String keyword, Pageable pageable, String email) {
        String normalizedLevel = StringUtils.hasText(level) ? level.toUpperCase() : null;
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        Page<Kanji> items = normalizedKeyword == null
                ? (normalizedLevel == null
                    ? kanjiRepository.findAll(pageable)
                    : kanjiRepository.findByJlptLevel_Code(normalizedLevel, pageable))
                : kanjiRepository.search(normalizedLevel, normalizedKeyword, pageable);
        Set<Long> learnedIds = progressService.learnedIds(email, "kanji", items.getContent().stream()
                .map(Kanji::getId).collect(Collectors.toList()));
        Page<KanjiResponse> page = items.map(item ->
                EntityMapper.toKanji(item, learnedIds.contains(item.getId())));
        return PageResponse.from(page);
    }

    public KanjiResponse kanjiById(Long id, String email) {
        Kanji item = kanjiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Kanji"));
        boolean learned = progressService.learnedIds(email, "kanji", Collections.singletonList(id)).contains(id);
        return EntityMapper.toKanji(item, learned);
    }

    @Transactional
    public KanjiResponse createKanji(KanjiRequest request) {
        JlptLevel level = levelRepository.findById(request.getJlptLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        Kanji entity = new Kanji();
        applyKanji(entity, level, request);
        return EntityMapper.toKanji(kanjiRepository.save(entity));
    }

    @Transactional
    public List<KanjiResponse> createKanjiBatch(List<KanjiRequest> requests) {
        validateBatch(requests);
        Map<Long, JlptLevel> levels = findLevels(requests.stream()
                .map(KanjiRequest::getJlptLevelId)
                .collect(Collectors.toList()));
        List<Kanji> entities = new ArrayList<>(requests.size());
        for (KanjiRequest request : requests) {
            Kanji entity = new Kanji();
            applyKanji(entity, requireLevel(levels, request.getJlptLevelId()), request);
            entities.add(entity);
        }
        return kanjiRepository.saveAll(entities).stream()
                .map(EntityMapper::toKanji)
                .collect(Collectors.toList());
    }

    @Transactional
    public KanjiResponse updateKanji(Long id, KanjiRequest request) {
        Kanji entity = kanjiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Kanji"));
        JlptLevel level = levelRepository.findById(request.getJlptLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        applyKanji(entity, level, request);
        return EntityMapper.toKanji(kanjiRepository.save(entity));
    }

    @Transactional
    public void deleteKanji(Long id) {
        if (!kanjiRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy Kanji");
        kanjiRepository.deleteById(id);
    }

    public PageResponse<GrammarResponse> grammar(String level, String keyword, Pageable pageable, String email) {
        String normalizedLevel = StringUtils.hasText(level) ? level.toUpperCase() : null;
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        Page<Grammar> items = normalizedKeyword == null
                ? (normalizedLevel == null
                    ? grammarRepository.findAll(pageable)
                    : grammarRepository.findByJlptLevel_Code(normalizedLevel, pageable))
                : grammarRepository.search(normalizedLevel, normalizedKeyword, pageable);
        Set<Long> learnedIds = progressService.learnedIds(email, "grammar", items.getContent().stream()
                .map(Grammar::getId).collect(Collectors.toList()));
        Page<GrammarResponse> page = items.map(item ->
                EntityMapper.toGrammar(item, learnedIds.contains(item.getId())));
        return PageResponse.from(page);
    }

    public GrammarResponse grammarById(Long id, String email) {
        Grammar item = grammarRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ngữ pháp"));
        boolean learned = progressService.learnedIds(email, "grammar", Collections.singletonList(id)).contains(id);
        return EntityMapper.toGrammar(item, learned);
    }

    @Transactional
    public GrammarResponse createGrammar(GrammarRequest request) {
        JlptLevel level = levelRepository.findById(request.getJlptLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        Grammar entity = new Grammar();
        applyGrammar(entity, level, request);
        return EntityMapper.toGrammar(grammarRepository.save(entity));
    }

    @Transactional
    public List<GrammarResponse> createGrammarBatch(List<GrammarRequest> requests) {
        validateBatch(requests);
        Map<Long, JlptLevel> levels = findLevels(requests.stream()
                .map(GrammarRequest::getJlptLevelId)
                .collect(Collectors.toList()));
        List<Grammar> entities = new ArrayList<>(requests.size());
        for (GrammarRequest request : requests) {
            Grammar entity = new Grammar();
            applyGrammar(entity, requireLevel(levels, request.getJlptLevelId()), request);
            entities.add(entity);
        }
        return grammarRepository.saveAll(entities).stream()
                .map(EntityMapper::toGrammar)
                .collect(Collectors.toList());
    }

    @Transactional
    public GrammarResponse updateGrammar(Long id, GrammarRequest request) {
        Grammar entity = grammarRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ngữ pháp"));
        JlptLevel level = levelRepository.findById(request.getJlptLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        applyGrammar(entity, level, request);
        return EntityMapper.toGrammar(grammarRepository.save(entity));
    }

    @Transactional
    public void deleteGrammar(Long id) {
        if (!grammarRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy ngữ pháp");
        grammarRepository.deleteById(id);
    }

    private void applyVocabulary(Vocabulary entity, JlptLevel level, VocabularyRequest request) {
        entity.setJlptLevel(level);
        entity.setKanji(request.getKanji());
        entity.setHiragana(request.getHiragana());
        entity.setKatakana(request.getKatakana());
        entity.setRomaji(request.getRomaji());
        entity.setMeaningVi(request.getMeaningVi());
        entity.setWordType(request.getWordType());
    }

    private void applyKanji(Kanji entity, JlptLevel level, KanjiRequest request) {
        entity.setJlptLevel(level);
        entity.setCharacter(request.getCharacter());
        entity.setHiragana(request.getHiragana());
        entity.setOnReading(request.getOnReading());
        entity.setKunReading(request.getKunReading());
        entity.setMeaningVi(request.getMeaningVi());
        entity.setStrokeCount(request.getStrokeCount());
        entity.setRadical(request.getRadical());
    }

    private void applyGrammar(Grammar entity, JlptLevel level, GrammarRequest request) {
        entity.setJlptLevel(level);
        entity.setTitle(request.getTitle());
        entity.setStructureText(request.getStructureText());
        entity.setMeaningVi(request.getMeaningVi());
        entity.setUsageDetail(request.getUsageDetail());
        entity.setSimilarPatterns(request.getSimilarPatterns());
        entity.setDistinctions(request.getDistinctions());
    }

    private void validateBatch(List<?> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new AuthValidationException("Hãy nhập ít nhất một dòng dữ liệu");
        }
        if (requests.contains(null)) {
            throw new AuthValidationException("Dữ liệu mỗi dòng không được để trống");
        }
        if (requests.size() > MAX_BULK_ITEMS) {
            throw new AuthValidationException("Mỗi lần chỉ được nhập tối đa " + MAX_BULK_ITEMS + " dòng");
        }
    }

    private Map<Long, JlptLevel> findLevels(List<Long> levelIds) {
        if (levelIds.stream().anyMatch(id -> id == null)) {
            throw new AuthValidationException("Mỗi dòng cần có cấp độ JLPT");
        }
        Map<Long, JlptLevel> levels = new HashMap<>();
        for (JlptLevel level : levelRepository.findAllById(levelIds)) {
            levels.put(level.getId(), level);
        }
        return levels;
    }

    private JlptLevel requireLevel(Map<Long, JlptLevel> levels, Long levelId) {
        JlptLevel level = levels.get(levelId);
        if (level == null) {
            throw new ResourceNotFoundException("Không tìm thấy cấp độ JLPT");
        }
        return level;
    }
}

