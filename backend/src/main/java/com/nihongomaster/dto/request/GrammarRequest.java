package com.nihongomaster.dto.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class GrammarRequest {
    @NotNull
    private Long jlptLevelId;
    @NotBlank
    private String title;
    private String structureText;
    @NotBlank
    private String meaningVi;
    private String usageDetail;
    private String similarPatterns;
    private String distinctions;

    public GrammarRequest() {
    }

    public Long getJlptLevelId() {
        return jlptLevelId;
    }

    public void setJlptLevelId(Long jlptLevelId) {
        this.jlptLevelId = jlptLevelId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStructureText() {
        return structureText;
    }

    public void setStructureText(String structureText) {
        this.structureText = structureText;
    }

    public String getMeaningVi() {
        return meaningVi;
    }

    public void setMeaningVi(String meaningVi) {
        this.meaningVi = meaningVi;
    }

    public String getUsageDetail() {
        return usageDetail;
    }

    public void setUsageDetail(String usageDetail) {
        this.usageDetail = usageDetail;
    }

    public String getSimilarPatterns() {
        return similarPatterns;
    }

    public void setSimilarPatterns(String similarPatterns) {
        this.similarPatterns = similarPatterns;
    }

    public String getDistinctions() {
        return distinctions;
    }

    public void setDistinctions(String distinctions) {
        this.distinctions = distinctions;
    }
}

