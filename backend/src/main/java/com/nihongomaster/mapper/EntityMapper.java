package com.nihongomaster.mapper;

import com.nihongomaster.dto.response.*;
import com.nihongomaster.entity.*;

public final class EntityMapper {
    private EntityMapper() {}

    public static JlptLevelResponse toLevel(JlptLevel level) {
        return new JlptLevelResponse(level.getId(), level.getCode(), level.getName(), level.getDescription());
    }

    public static VocabularyResponse toVocabulary(Vocabulary item) {
        return toVocabulary(item, false);
    }

    public static VocabularyResponse toVocabulary(Vocabulary item, boolean learned) {
        return new VocabularyResponse(
                item.getId(), item.getKanji(), item.getHiragana(), item.getKatakana(),
                item.getRomaji(), item.getMeaningVi(), item.getWordType(), toLevel(item.getJlptLevel()), learned);
    }

    public static KanjiResponse toKanji(Kanji item) {
        return toKanji(item, false);
    }

    public static KanjiResponse toKanji(Kanji item, boolean learned) {
        return new KanjiResponse(
                item.getId(), item.getCharacter(), item.getHiragana(), item.getOnReading(),
                item.getKunReading(), item.getMeaningVi(), item.getStrokeCount(),
                item.getRadical(), toLevel(item.getJlptLevel()), learned);
    }

    public static GrammarResponse toGrammar(Grammar item) {
        return toGrammar(item, false);
    }

    public static GrammarResponse toGrammar(Grammar item, boolean learned) {
        return new GrammarResponse(
                item.getId(), item.getTitle(), item.getStructureText(), item.getMeaningVi(),
                item.getUsageDetail(), item.getSimilarPatterns(), item.getDistinctions(),
                toLevel(item.getJlptLevel()), learned);
    }
}

