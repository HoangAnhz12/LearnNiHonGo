package com.nihongomaster.entity;

import javax.persistence.*;

@Entity
@Table(name = "kanji")
public class Kanji extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jlpt_level_id", nullable = false)
    private JlptLevel jlptLevel;

    @Column(name = "character", nullable = false)
    private String character;

    private String hiragana;
    @Column(name = "on_reading") private String onReading;
    @Column(name = "kun_reading") private String kunReading;
    @Column(name = "meaning_vi", nullable = false) private String meaningVi;
    @Column(name = "stroke_count") private Integer strokeCount;
    private String radical;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public JlptLevel getJlptLevel() { return jlptLevel; }
    public void setJlptLevel(JlptLevel jlptLevel) { this.jlptLevel = jlptLevel; }
    public String getCharacter() { return character; }
    public void setCharacter(String character) { this.character = character; }
    public String getHiragana() { return hiragana; }
    public void setHiragana(String hiragana) { this.hiragana = hiragana; }
    public String getOnReading() { return onReading; }
    public void setOnReading(String onReading) { this.onReading = onReading; }
    public String getKunReading() { return kunReading; }
    public void setKunReading(String kunReading) { this.kunReading = kunReading; }
    public String getMeaningVi() { return meaningVi; }
    public void setMeaningVi(String meaningVi) { this.meaningVi = meaningVi; }
    public Integer getStrokeCount() { return strokeCount; }
    public void setStrokeCount(Integer strokeCount) { this.strokeCount = strokeCount; }
    public String getRadical() { return radical; }
    public void setRadical(String radical) { this.radical = radical; }
}

