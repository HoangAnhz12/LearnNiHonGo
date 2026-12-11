package com.nihongomaster.dto.response;

public class KanjiResponse {
    private final Long id;
    private final String character;
    private final String hiragana;
    private final String onReading;
    private final String kunReading;
    private final String meaningVi;
    private final Integer strokeCount;
    private final String radical;
    private final JlptLevelResponse level;
    private final boolean learned;

    public KanjiResponse(Long id, String character, String hiragana, String onReading,
                         String kunReading, String meaningVi, Integer strokeCount,
                         String radical, JlptLevelResponse level, boolean learned) {
        this.id = id;
        this.character = character;
        this.hiragana = hiragana;
        this.onReading = onReading;
        this.kunReading = kunReading;
        this.meaningVi = meaningVi;
        this.strokeCount = strokeCount;
        this.radical = radical;
        this.level = level;
        this.learned = learned;
    }

    public Long getId() {
        return id;
    }

    public String getCharacter() {
        return character;
    }

    public String getHiragana() {
        return hiragana;
    }

    public String getOnReading() {
        return onReading;
    }

    public String getKunReading() {
        return kunReading;
    }

    public String getMeaningVi() {
        return meaningVi;
    }

    public Integer getStrokeCount() {
        return strokeCount;
    }

    public String getRadical() {
        return radical;
    }

    public JlptLevelResponse getLevel() {
        return level;
    }

    public boolean isLearned() {
        return learned;
    }
}

