package com.nihongomaster.dto.response;

public class GrammarResponse {
    private final Long id;
    private final String title;
    private final String structureText;
    private final String meaningVi;
    private final String usageDetail;
    private final String similarPatterns;
    private final String distinctions;
    private final JlptLevelResponse level;
    private final boolean learned;

    public GrammarResponse(Long id, String title, String structureText, String meaningVi,
                           String usageDetail, String similarPatterns, String distinctions,
                           JlptLevelResponse level, boolean learned) {
        this.id = id;
        this.title = title;
        this.structureText = structureText;
        this.meaningVi = meaningVi;
        this.usageDetail = usageDetail;
        this.similarPatterns = similarPatterns;
        this.distinctions = distinctions;
        this.level = level;
        this.learned = learned;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStructureText() {
        return structureText;
    }

    public String getMeaningVi() {
        return meaningVi;
    }

    public String getUsageDetail() {
        return usageDetail;
    }

    public String getSimilarPatterns() {
        return similarPatterns;
    }

    public String getDistinctions() {
        return distinctions;
    }

    public JlptLevelResponse getLevel() {
        return level;
    }

    public boolean isLearned() {
        return learned;
    }
}

