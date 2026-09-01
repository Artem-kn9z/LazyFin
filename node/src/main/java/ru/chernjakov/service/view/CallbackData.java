package ru.chernjakov.service.view;

/**
 * Формат callback_data для Inline-кнопок.
 * <pre>
 * cat:FOOD:42
 * op:delete:42
 * op:edit:42
 * </pre>
 */
public final class CallbackData {
    public static final String PREFIX_CATEGORY = "cat";
    public static final String PREFIX_OPERATION = "op";
    public static final String ACTION_DELETE = "delete";
    public static final String ACTION_EDIT = "edit";

    private CallbackData() {
    }

    public static String category(String categoryName, Long operationId) {
        return PREFIX_CATEGORY + ":" + categoryName + ":" + operationId;
    }

    public static String delete(Long operationId) {
        return PREFIX_OPERATION + ":" + ACTION_DELETE + ":" + operationId;
    }

    public static String edit(Long operationId) {
        return PREFIX_OPERATION + ":" + ACTION_EDIT + ":" + operationId;
    }

    public static Parsed parse(String data) {
        if (data == null || data.isBlank()) {
            return null;
        }
        var parts = data.split(":");
        if (parts.length != 3) {
            return null;
        }
        try {
            return new Parsed(parts[0], parts[1], Long.parseLong(parts[2]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public record Parsed(String prefix, String actionOrCategory, Long operationId) {
        public boolean isCategory() {
            return PREFIX_CATEGORY.equals(prefix);
        }

        public boolean isDelete() {
            return PREFIX_OPERATION.equals(prefix) && ACTION_DELETE.equals(actionOrCategory);
        }

        public boolean isEdit() {
            return PREFIX_OPERATION.equals(prefix) && ACTION_EDIT.equals(actionOrCategory);
        }
    }
}
