package com.javaorai.common.text;

public final class TextInspector {

    private TextInspector() {
    }

    public static int countNonCodeChars(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        String withoutCode = text.replaceAll("(?s)```.*?```", "");
        return withoutCode.replaceAll("\\s+", "").length();
    }

    public static int countKeywordCoverage(String text, String[] terms) {
        if (text == null || text.isBlank() || terms == null || terms.length == 0) {
            return 0;
        }
        int matched = 0;
        String lower = text.toLowerCase();
        for (String term : terms) {
            if (lower.contains(term.toLowerCase())) {
                matched++;
            }
        }
        return (int) Math.round((matched * 100.0) / terms.length);
    }
}
