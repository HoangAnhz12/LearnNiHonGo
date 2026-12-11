package com.nihongomaster.dto.response;

public class VocabularyResponse {
    private final Long id;
    private final String kanji;
    private final String hiragana;
    private final String katakana;
    private final String romaji;
    private final String meaningVi;
    private final String wordType;
    private final JlptLevelResponse level;
    private final boolean learned;

    public VocabularyResponse(Long id, String kanji, String hiragana, String katakana,
                              String romaji, String meaningVi, String wordType,
                              JlptLevelResponse level, boolean learned) {
        this.id = id;
        this.kanji = kanji;
        this.hiragana = hiragana;
        this.katakana = katakana;
        this.romaji = romaji;
        this.meaningVi = meaningVi;
        this.wordType = wordType;
        this.level = level;
        this.learned = learned;
    }

    public Long getId() {
        return id;
    }

    public String getKanji() {
        return kanji;
    }

    public String getHiragana() {
        return hiragana;
    }

    public String getKatakana() {
        return katakana;
    }

    public String getRomaji() {
        return romaji;
    }

    public String getMeaningVi() {
        return meaningVi;
    }

    public String getWordType() {
        return wordType;
    }

    public JlptLevelResponse getLevel() {
        return level;
    }

    public boolean isLearned() {
        return learned;
    }
}

