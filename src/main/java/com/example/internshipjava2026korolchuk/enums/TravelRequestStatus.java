package com.example.internshipjava2026korolchuk.enums;

public enum TravelRequestStatus {
    DRAFT,
    SUBMITTED,
    APPROVED,
    REJECTED;

    public static class Names {
        public static final String DRAFT = "DRAFT";
        public static final String SUBMITTED = "SUBMITTED";
        public static final String APPROVED = "APPROVED";
        public static final String REJECTED = "REJECTED";
    }
}
