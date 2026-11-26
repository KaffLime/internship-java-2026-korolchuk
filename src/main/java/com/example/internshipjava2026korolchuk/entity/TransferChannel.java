package com.example.internshipjava2026korolchuk.entity;

public enum TransferChannel {
    KAFKA,
    RABBIT_MQ,
    REST;

    public static class Names {
        public static final String KAFKA = "KAFKA";
        public static final String RABBIT_MQ = "RABBIT_MQ";
        public static final String REST = "REST";
    }
}
