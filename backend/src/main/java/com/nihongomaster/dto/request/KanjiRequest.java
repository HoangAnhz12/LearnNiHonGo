package com.nihongomaster.dto.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class KanjiRequest {
    @NotNull
    private Long jlptLevelId;
    @NotBlank
    private String character;
    private String hiragana;
    private String onReading;
    private String kunReading;
    @NotBlank
    private String meaningVi;
    private Integer strokeCount;
    private String radical;

    public KanjiRequest() {
    }

    public Long getJlptLevelId() {
        return jlptLevelId;
    }

    public void setJlptLevelId(Long jlptLevelId) {
        this.jlptLevelId = jlptLevelId;
    }

    public String getCharacter() {
        return character;
    }

    public void setCharacter(String character) {
        this.character = character;
    }

    public String getHiragana() {
        return hiragana;
    }

    public void setHiragana(String hiragana) {
        this.hiragana = hiragana;
    }

    public String getOnReading() {
        return onReading;
    }

    public void setOnReading(String onReading) {
        this.onReading = onReading;
    }

    public String getKunReading() {
        return kunReading;
    }

    public void setKunReading(String kunReading) {
        this.kunReading = kunReading;
    }

    public String getMeaningVi() {
        return meaningVi;
    }

    public void setMeaningVi(String meaningVi) {
        this.meaningVi = meaningVi;
    }

    public Integer getStrokeCount() {
        return strokeCount;
    }

    public void setStrokeCount(Integer strokeCount) {
        this.strokeCount = strokeCount;
    }

    public String getRadical() {
        return radical;
    }

    public void setRadical(String radical) {
        this.radical = radical;
    }
}

