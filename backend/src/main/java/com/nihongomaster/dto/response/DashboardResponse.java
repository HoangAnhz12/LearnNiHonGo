package com.nihongomaster.dto.response;

import java.util.List;

public class DashboardResponse {
    private final List<JlptLevelResponse> levels;
    private final long vocabularyCount;
    private final long kanjiCount;
    private final long grammarCount;

    public DashboardResponse(List<JlptLevelResponse> levels, long vocabularyCount,
                            long kanjiCount, long grammarCount) {
        this.levels = levels;
        this.vocabularyCount = vocabularyCount;
        this.kanjiCount = kanjiCount;
        this.grammarCount = grammarCount;
    }

    public List<JlptLevelResponse> getLevels() {
        return levels;
    }

    public long getVocabularyCount() {
        return vocabularyCount;
    }

    public long getKanjiCount() {
        return kanjiCount;
    }

    public long getGrammarCount() {
        return grammarCount;
    }
}
