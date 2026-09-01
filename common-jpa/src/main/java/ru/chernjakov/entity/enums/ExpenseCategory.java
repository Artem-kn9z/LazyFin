package ru.chernjakov.entity.enums;

public enum ExpenseCategory {
    FOOD("🍔 Еда / Рестораны"),
    TRANSPORT("🚗 Транспорт"),
    HOME("🏠 Дом / Быт"),
    OTHER("➕ Другое");

    private final String buttonLabel;

    ExpenseCategory(String buttonLabel) {
        this.buttonLabel = buttonLabel;
    }

    public String getButtonLabel() {
        return buttonLabel;
    }

    public static ExpenseCategory fromName(String name) {
        for (ExpenseCategory category : values()) {
            if (category.name().equalsIgnoreCase(name)) {
                return category;
            }
        }
        return null;
    }
}
