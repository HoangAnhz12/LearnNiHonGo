package com.nihongomaster.dto.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class VocabularyRequest {
    @NotNull
    private Long jlptLevelId;
    private String kanji;
    @NotBlank
    private String hiragana;
    private String katakana;
    private String romaji;
    @NotBlank
    private String meaningVi;
    private String wordType;

    public VocabularyRequest() {
    }

    public Long getJlptLevelId() {
        return jlptLevelId;
    }

    public void setJlptLevelId(Long jlptLevelId) {
        this.jlptLevelId = jlptLevelId;
    }

    public String getKanji() {
        return kanji;
    }

    public void setKanji(String kanji) {
        this.kanji = kanji;
    }

    public String getHiragana() {
        return hiragana;
    }

    public void setHiragana(String hiragana) {
        this.hiragana = hiragana;
    }

    public String getKatakana() {
        return katakana;
    }

    public void setKatakana(String katakana) {
        this.katakana = katakana;
    }

    public String getRomaji() {
        return romaji;
    }

    public void setRomaji(String romaji) {
        this.romaji = romaji;
    }

    public String getMeaningVi() {
        return meaningVi;
    }

    public void setMeaningVi(String meaningVi) {
        this.meaningVi = meaningVi;
    }

    public String getWordType() {
        return wordType;
    }

    public void setWordType(String wordType) {
        this.wordType = wordType;
    }
}

