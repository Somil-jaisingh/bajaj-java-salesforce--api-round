package com.chitkara.bfhl.service;

import com.chitkara.bfhl.dto.BfhlRequest;
import com.chitkara.bfhl.dto.BfhlResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of BfhlService.
 *
 * Processing rules:
 *  - A token is "numeric" if it parses as a valid integer (may be multi-digit).
 *  - A token is "alphabetic" if every character in it is a letter (A-Z / a-z).
 *  - A token is "special" if it is a single character that is not a letter or digit.
 *  - Numbers → split into even / odd lists (stored as strings).
 *  - Alphabets → converted to uppercase before storing.
 *  - sum → sum of all numeric tokens (returned as string).
 *  - concat_string → collect every individual alphabetic character from the input
 *    (maintaining original order across all tokens), reverse the full collection,
 *    then apply alternating caps: index 0 → uppercase, index 1 → lowercase, ...
 */
@Service
public class BfhlServiceImpl implements BfhlService {

    // ── Injected from application.properties ─────────────────────────────────
    @Value("${app.user.full-name}")
    private String fullName;           // e.g. "john doe"

    @Value("${app.user.dob}")
    private String dob;                // e.g. "17091999"

    @Value("${app.user.email}")
    private String email;

    @Value("${app.user.roll-number}")
    private String rollNumber;
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public BfhlResponse processData(BfhlRequest request) {

        List<String> data = request.getData();

        List<String> evenNumbers      = new ArrayList<>();
        List<String> oddNumbers       = new ArrayList<>();
        List<String> alphabets        = new ArrayList<>();
        List<String> specialChars     = new ArrayList<>();
        long         numericSum       = 0L;

        // Collect individual alphabet characters (in order) for concat_string
        List<Character> allAlphaChars = new ArrayList<>();

        for (String token : data) {
            if (isNumeric(token)) {
                // ── Numeric token ─────────────────────────────────────────
                long value = Long.parseLong(token);
                numericSum += value;

                if (Math.abs(value) % 2 == 0) {
                    evenNumbers.add(token);
                } else {
                    oddNumbers.add(token);
                }

            } else if (isAlphabetic(token)) {
                // ── Alphabetic token ──────────────────────────────────────
                alphabets.add(token.toUpperCase());

                // Collect individual characters for concat logic
                for (char c : token.toCharArray()) {
                    allAlphaChars.add(c);
                }

            } else if (token.length() == 1) {
                // ── Single special character ──────────────────────────────
                specialChars.add(token);

            } else {
                // ── Multi-char token with mixed content ───────────────────
                // Treat entire token as special (add as-is)
                specialChars.add(token);
            }
        }

        // ── Build concat_string ───────────────────────────────────────────────
        // Reverse the collected chars, then apply alternating caps (0-indexed)
        String concatString = buildConcatString(allAlphaChars);

        // ── Build user_id ─────────────────────────────────────────────────────
        // Format: full_name (spaces → underscores, lowercase) + "_" + ddmmyyyy
        String userId = fullName.trim().toLowerCase().replace(" ", "_") + "_" + dob;

        return BfhlResponse.builder()
                .isSuccess(true)
                .userId(userId)
                .email(email)
                .rollNumber(rollNumber)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialChars)
                .sum(String.valueOf(numericSum))
                .concatString(concatString)
                .build();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Returns true if the token represents a valid integer (positive or negative).
     * Single '-' or '+' alone is NOT numeric.
     */
    private boolean isNumeric(String token) {
        if (token == null || token.isEmpty()) return false;
        try {
            Long.parseLong(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Returns true if every character in the token is an ASCII letter.
     */
    private boolean isAlphabetic(String token) {
        if (token == null || token.isEmpty()) return false;
        for (char c : token.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Builds the alternating-caps concat string:
     *  1. Take all individual alphabetic chars collected in order.
     *  2. Reverse the list.
     *  3. Apply alternating caps: even index → uppercase, odd index → lowercase.
     *
     * Example: input chars [a, b, c, d] → reversed [d, c, b, a]
     *          → alternating caps → DcBa
     */
    private String buildConcatString(List<Character> chars) {
        if (chars.isEmpty()) return "";

        // Reverse
        List<Character> reversed = new ArrayList<>(chars);
        java.util.Collections.reverse(reversed);

        // Alternating caps
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < reversed.size(); i++) {
            char c = reversed.get(i);
            if (i % 2 == 0) {
                sb.append(Character.toUpperCase(c));
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }
}
