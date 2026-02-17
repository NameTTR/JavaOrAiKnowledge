package com.javaorai.content.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ContentFingerprintUtils {

    private ContentFingerprintUtils() {
    }

    public static String normalizeTitle(String title) {
        return normalizeText(title);
    }

    public static String normalizeBody(String body) {
        return normalizeText(body);
    }

    public static String md5Hex(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 algorithm unavailable", e);
        }
    }

    public static long simhash64(String normalized) {
        List<String> tokens = tokenize(normalized);
        int[] bits = new int[64];
        for (String token : tokens) {
            long hash = fnv1a64(token);
            for (int i = 0; i < 64; i++) {
                boolean bit = ((hash >>> i) & 1L) == 1L;
                bits[i] += bit ? 1 : -1;
            }
        }
        long result = 0L;
        for (int i = 0; i < 64; i++) {
            if (bits[i] > 0) {
                result |= (1L << i);
            }
        }
        return result;
    }

    public static int hammingDistance(long a, long b) {
        return Long.bitCount(a ^ b);
    }

    private static String normalizeText(String raw) {
        if (raw == null) {
            return "";
        }
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        normalized = normalized.replaceAll("```[\\s\\S]*?```", " ");
        normalized = normalized.replaceAll("`[^`]*`", " ");
        normalized = normalized.replaceAll("[^\\p{L}\\p{N}\\s]", " ");
        normalized = normalized.replaceAll("\\s+", " ").trim();
        return normalized;
    }

    private static List<String> tokenize(String normalized) {
        List<String> tokens = new ArrayList<>();
        if (normalized.isBlank()) {
            return tokens;
        }
        String[] words = normalized.split(" ");
        for (String word : words) {
            if (word.length() >= 2) {
                tokens.add(word);
                continue;
            }
            if (!word.isBlank()) {
                tokens.add(word);
            }
        }
        return tokens;
    }

    private static long fnv1a64(String data) {
        long hash = 0xcbf29ce484222325L;
        for (byte b : data.getBytes(StandardCharsets.UTF_8)) {
            hash ^= (b & 0xff);
            hash *= 0x100000001b3L;
        }
        return hash;
    }
}
