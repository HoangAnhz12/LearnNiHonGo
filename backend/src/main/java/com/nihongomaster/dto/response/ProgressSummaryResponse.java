package com.nihongomaster.dto.response;

public class ProgressSummaryResponse {
    private final Category vocabulary;
    private final Category kanji;
    private final Category grammar;

    public ProgressSummaryResponse(Category vocabulary, Category kanji, Category grammar) {
        this.vocabulary = vocabulary;
        this.kanji = kanji;
        this.grammar = grammar;
    }

    public Category getVocabulary() {
        return vocabulary;
    }

    public Category getKanji() {
        return kanji;
    }

    public Category getGrammar() {
        return grammar;
    }

    public static class Category {
        private final long learned;
        private final long total;

        public Category(long learned, long total) {
            this.learned = learned;
            this.total = total;
        }

        public long getLearned() {
            return learned;
        }

        public long getTotal() {
            return total;
        }
    }
}
