package com.nihongomaster.entity;

import javax.persistence.*;

@Entity
@Table(name = "vocabulary")
public class Vocabulary extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jlpt_level_id", nullable = false)
    private JlptLevel jlptLevel;

    private String kanji;

    @Column(nullable = false)
    private String hiragana;

    private String katakana;
    private String romaji;

    @Column(name = "meaning_vi", nullable = false)
    private String meaningVi;

    @Column(name = "word_type")
    private String wordType;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public JlptLevel getJlptLevel() { return jlptLevel; }
    public void setJlptLevel(JlptLevel jlptLevel) { this.jlptLevel = jlptLevel; }
    public String getKanji() { return kanji; }
    public void setKanji(String kanji) { this.kanji = kanji; }
    public String getHiragana() { return hiragana; }
    public void setHiragana(String hiragana) { this.hiragana = hiragana; }
    public String getKatakana() { return katakana; }
    public void setKatakana(String katakana) { this.katakana = katakana; }
    public String getRomaji() { return romaji; }
    public void setRomaji(String romaji) { this.romaji = romaji; }
    public String getMeaningVi() { return meaningVi; }
    public void setMeaningVi(String meaningVi) { this.meaningVi = meaningVi; }
    public String getWordType() { return wordType; }
    public void setWordType(String wordType) { this.wordType = wordType; }
}

