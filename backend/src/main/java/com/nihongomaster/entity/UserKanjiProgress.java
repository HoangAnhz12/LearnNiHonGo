package com.nihongomaster.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_kanji")
public class UserKanjiProgress extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "kanji_id", nullable = false)
    private Long kanjiId;

    @Column(nullable = false)
    private boolean learned;

    @Column(name = "learned_count", nullable = false)
    private int learnedCount;

    @Column(name = "last_learned_at")
    private LocalDateTime lastLearnedAt;

    protected UserKanjiProgress() {
    }

    public UserKanjiProgress(Long userId, Long kanjiId) {
        this.userId = userId;
        this.kanjiId = kanjiId;
    }

    public Long getKanjiId() {
        return kanjiId;
    }

    public boolean isLearned() {
        return learned;
    }

    public void markLearned() {
        if (!learned) {
            learnedCount++;
        }
        learned = true;
        lastLearnedAt = LocalDateTime.now();
    }

    public void setLearned(boolean learned) {
        this.learned = learned;
    }
}
