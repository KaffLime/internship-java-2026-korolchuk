package com.example.internshipjava2026korolchuk.enums;

public enum TransferChannel {
    KAFKA,
    RABBIT_MQ,
    FEIGN;

    public static class Names {
        public static final String KAFKA = "KAFKA";
        public static final String RABBIT_MQ = "RABBIT_MQ";
        public static final String FEIGN = "FEIGN";
    }
}
