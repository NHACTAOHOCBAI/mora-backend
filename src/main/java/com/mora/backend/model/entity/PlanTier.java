package com.mora.backend.model.entity;

/** Product entitlements. Prices intentionally live outside this enum until billing is enabled. */
public enum PlanTier {
    FREE(2, 10, 300_000L, "Free"),
    PRO(10, 15, 3_000_000L, "Pro"),
    TEAM(25, 20, 12_000_000L, "Team");

    public static final int MAX_DOCUMENT_BYTES = 15 * 1024 * 1024;
    private final int maxDocumentsPerSpace;
    public int getMaxDocumentsPerSpace() { return maxDocumentsPerSpace; }
    private final int maxOwnedSpaces;
    private final long monthlyTokenLimit;
    private final String displayName;
    PlanTier(int maxOwnedSpaces, int documents, long monthlyTokenLimit, String displayName) {
        this.maxDocumentsPerSpace = documents;
        this.maxOwnedSpaces = maxOwnedSpaces;
        this.monthlyTokenLimit = monthlyTokenLimit;
        this.displayName = displayName;
    }
    public int getMaxOwnedSpaces() { return maxOwnedSpaces; }
    public long getMonthlyTokenLimit() { return monthlyTokenLimit; }
    public String getDisplayName() { return displayName; }
}
