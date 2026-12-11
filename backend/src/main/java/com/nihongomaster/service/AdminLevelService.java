package com.nihongomaster.service;

import com.nihongomaster.dto.request.JlptLevelRequest;
import com.nihongomaster.dto.response.JlptLevelResponse;
import com.nihongomaster.entity.JlptLevel;
import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.mapper.EntityMapper;
import com.nihongomaster.repository.GrammarRepository;
import com.nihongomaster.repository.JlptLevelRepository;
import com.nihongomaster.repository.KanjiRepository;
import com.nihongomaster.repository.QuizRepository;
import com.nihongomaster.repository.UserRepository;
import com.nihongomaster.repository.VocabularyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminLevelService {
    private final JlptLevelRepository levelRepository;
    private final VocabularyRepository vocabularyRepository;
    private final KanjiRepository kanjiRepository;
    private final GrammarRepository grammarRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    public AdminLevelService(JlptLevelRepository levelRepository,
                             VocabularyRepository vocabularyRepository,
                             KanjiRepository kanjiRepository,
                             GrammarRepository grammarRepository,
                             QuizRepository quizRepository,
                             UserRepository userRepository) {
        this.levelRepository = levelRepository;
        this.vocabularyRepository = vocabularyRepository;
        this.kanjiRepository = kanjiRepository;
        this.grammarRepository = grammarRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<JlptLevelResponse> levels() {
        return levelRepository.findAll().stream().map(EntityMapper::toLevel)
                .collect(Collectors.toList());
    }

    @Transactional
    public JlptLevelResponse create(JlptLevelRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (levelRepository.findByCode(code).isPresent()) {
            throw new AuthValidationException("Mã cấp độ JLPT đã tồn tại");
        }
        JlptLevel level = new JlptLevel();
        apply(level, request, code);
        return EntityMapper.toLevel(levelRepository.save(level));
    }

    @Transactional
    public JlptLevelResponse update(Long id, JlptLevelRequest request) {
        JlptLevel level = levelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        String code = request.getCode().trim().toUpperCase();
        if (levelRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new AuthValidationException("Mã cấp độ JLPT đã tồn tại");
        }
        apply(level, request, code);
        return EntityMapper.toLevel(levelRepository.save(level));
    }

    @Transactional
    public void delete(Long id) {
        JlptLevel level = levelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        if (vocabularyRepository.existsByJlptLevel_Id(id)
                || kanjiRepository.existsByJlptLevel_Id(id)
                || grammarRepository.existsByJlptLevel_Id(id)
                || quizRepository.existsByJlptLevel_Id(id)
                || userRepository.existsByLearningLevel_Id(id)) {
            throw new AuthValidationException("Không thể xóa cấp độ đang được nội dung hoặc tài khoản sử dụng");
        }
        levelRepository.delete(level);
    }

    private void apply(JlptLevel level, JlptLevelRequest request, String code) {
        level.setCode(code);
        level.setName(request.getName().trim());
        level.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
    }
}
