package com.task8.limit.enums;

public enum OperationStatus {
    RESERVED("Зарезервировано"),
    CONFIRMED("Подтверждено"),
    CANCELLED("Отменено"),
    RESTORED("Восстановлено");

    private final String description;

    OperationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}