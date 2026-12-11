package com.nihongomaster.dto.response;

public class AdminSummaryResponse {
    private final long totalUsers;
    private final long enabledUsers;
    private final long adminUsers;
    private final long learnerUsers;
    private final long vocabularyLearned;
    private final long kanjiLearned;
    private final long grammarLearned;
    private final long quizzes;

    public AdminSummaryResponse(long totalUsers, long enabledUsers, long adminUsers, long learnerUsers,
                                long vocabularyLearned, long kanjiLearned, long grammarLearned, long quizzes) {
        this.totalUsers = totalUsers;
        this.enabledUsers = enabledUsers;
        this.adminUsers = adminUsers;
        this.learnerUsers = learnerUsers;
        this.vocabularyLearned = vocabularyLearned;
        this.kanjiLearned = kanjiLearned;
        this.grammarLearned = grammarLearned;
        this.quizzes = quizzes;
    }

    public long getTotalUsers() { return totalUsers; }
    public long getEnabledUsers() { return enabledUsers; }
    public long getAdminUsers() { return adminUsers; }
    public long getLearnerUsers() { return learnerUsers; }
    public long getVocabularyLearned() { return vocabularyLearned; }
    public long getKanjiLearned() { return kanjiLearned; }
    public long getGrammarLearned() { return grammarLearned; }
    public long getQuizzes() { return quizzes; }
}
