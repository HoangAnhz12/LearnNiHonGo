package com.nihongomaster.entity;

import javax.persistence.*;

@Entity
@Table(name = "grammar")
public class Grammar extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jlpt_level_id", nullable = false)
    private JlptLevel jlptLevel;

    @Column(nullable = false)
    private String title;
    @Column(name = "structure_text") private String structureText;
    @Column(name = "meaning_vi", nullable = false) private String meaningVi;
    @Column(name = "usage_detail", columnDefinition = "TEXT") private String usageDetail;
    @Column(name = "similar_patterns") private String similarPatterns;
    private String distinctions;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public JlptLevel getJlptLevel() { return jlptLevel; }
    public void setJlptLevel(JlptLevel jlptLevel) { this.jlptLevel = jlptLevel; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStructureText() { return structureText; }
    public void setStructureText(String structureText) { this.structureText = structureText; }
    public String getMeaningVi() { return meaningVi; }
    public void setMeaningVi(String meaningVi) { this.meaningVi = meaningVi; }
    public String getUsageDetail() { return usageDetail; }
    public void setUsageDetail(String usageDetail) { this.usageDetail = usageDetail; }
    public String getSimilarPatterns() { return similarPatterns; }
    public void setSimilarPatterns(String similarPatterns) { this.similarPatterns = similarPatterns; }
    public String getDistinctions() { return distinctions; }
    public void setDistinctions(String distinctions) { this.distinctions = distinctions; }
}

