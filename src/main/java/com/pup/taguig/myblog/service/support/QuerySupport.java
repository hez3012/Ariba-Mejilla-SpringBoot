package com.pup.taguig.myblog.service.support;

import java.util.LinkedHashMap;
import java.util.Map;

public final class QuerySupport {

    private QuerySupport() {
    }

    public static class FieldValidationException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final Map<String, String> fieldErrors;

        public FieldValidationException(String field, String message) {
            super("Validation failed. Please check the highlighted fields.");
            Map<String, String> errors = new LinkedHashMap<>();
            errors.put(field, message);
            this.fieldErrors = errors;
        }

        public FieldValidationException(Map<String, String> fieldErrors) {
            super("Validation failed. Please check the highlighted fields.");
            this.fieldErrors = new LinkedHashMap<>(fieldErrors);
        }

        public Map<String, String> getFieldErrors() {
            return fieldErrors;
        }
    }

    public static int resolvePage(Integer page) {
        if (page == null) {
            return 1;
        }
        if (page < 1) {
            throw new FieldValidationException("page", "Page must be 1 or more.");
        }
        return page;
    }

    public static long offset(int page, int pageSize) {
        return (long) (page - 1) * pageSize;
    }

    public static String normalizeSearch(String q) {
        if (q == null) {
            return null;
        }
        String trimmed = q.trim();
        if (trimmed.length() > 255) {
            throw new FieldValidationException("q", "The search text must be at most 255 characters.");
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String escapeLike(String term) {
        if (term == null) {
            return null;
        }
        return term.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    public static void requirePositiveFilter(Long value, String field, String label) {
        if (value != null && value < 1) {
            throw new FieldValidationException(field, label + " must be a positive number.");
        }
    }

    public static String requireText(String raw, String field, String label, int maxLength) {
        String value = raw == null ? "" : raw.replace('\u00A0', ' ').trim();
        if (value.isEmpty()) {
            throw new FieldValidationException(field, label + " is required.");
        }
        if (value.length() > maxLength) {
            throw new FieldValidationException(field, label + " must be at most " + maxLength + " characters.");
        }
        return value;
    }

    public static String optionalText(String raw, String field, String label, int maxLength) {
        if (raw == null) {
            return null;
        }
        String value = raw.replace('\u00A0', ' ').trim();
        if (value.isEmpty()) {
            return null;
        }
        if (value.length() > maxLength) {
            throw new FieldValidationException(field, label + " must be at most " + maxLength + " characters.");
        }
        return value;
    }
}
