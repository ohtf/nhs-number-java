// SPDX-FileCopyrightText: 2026 Open Health Technology Foundation contributors
// SPDX-License-Identifier: MIT

package org.openhealthtechnology.nhsnumber;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Pattern;

/** NHS-family format, checksum and range checks. This API does not verify identity or issuance. */
public final class NhsNumber {
    private static final Pattern COMPACT = Pattern.compile("[0-9]{10}");
    private static final Pattern GROUPED = Pattern.compile("[0-9]{3}([ -])[0-9]{3}\\1[0-9]{4}");
    private static final Pattern IDENTIFIER = Pattern.compile("[0-9]{9}");

    private NhsNumber() {}

    /** Return ten ASCII digits, or empty for a malformed or null value. */
    public static Optional<String> standardiseFormat(String input) {
        if (input == null) {
            return Optional.empty();
        }
        int start = 0;
        int end = input.length();
        while (start < end && isWhitespace(input.charAt(start))) {
            start++;
        }
        while (end > start && isWhitespace(input.charAt(end - 1))) {
            end--;
        }
        if (end - start != 10 && end - start != 12) {
            return Optional.empty();
        }
        String trimmed = input.substring(start, end);
        if (COMPACT.matcher(trimmed).matches()) {
            return Optional.of(trimmed);
        }
        if (GROUPED.matcher(trimmed).matches()) {
            return Optional.of(trimmed.substring(0, 3) + trimmed.substring(4, 7) + trimmed.substring(8));
        }
        return Optional.empty();
    }

    /** Left-pad a non-negative integer to ten digits, or return empty if out of bounds. */
    public static Optional<String> standardiseFormat(long input) {
        if (input < 0 || input > NumberRange.FULL.end()) {
            return Optional.empty();
        }
        String digits = Long.toString(input);
        return Optional.of("0".repeat(10 - digits.length()) + digits);
    }

    /** Calculate Modulus 11 from nine ASCII digits. A result of 10 cannot be a check digit. */
    public static OptionalInt calculateChecksum(String identifier) {
        return isIdentifier(identifier) ? OptionalInt.of(mod11(identifier)) : OptionalInt.empty();
    }

    /** Calculate the Scottish CHI Modulus 10 digit from nine ASCII digits. */
    public static OptionalInt calculateChecksumMod10(String identifier) {
        return isIdentifier(identifier) ? OptionalInt.of(mod10(identifier)) : OptionalInt.empty();
    }

    /** Classify by numeric range, without validating the checksum or date. */
    public static Optional<Region> regionOf(String input) {
        return standardiseFormat(input).flatMap(digits -> regionOf(Long.parseLong(digits)));
    }

    /** Classify an integer by numeric range, without validating the checksum or date. */
    public static Optional<Region> regionOf(long input) {
        return Optional.ofNullable(NumberRange.classify(input));
    }

    /** Check shape, checksum and the calendar date where applicable. */
    public static boolean isValid(String input) {
        return isValid(input, ValidationOptions.DEFAULT);
    }

    /** Check a string with the supplied validation options. Null options are invalid. */
    public static boolean isValid(String input, ValidationOptions options) {
        return options != null && standardiseFormat(input).filter(digits -> valid(digits, options)).isPresent();
    }

    /** Check an integer after left-padding it to ten digits. */
    public static boolean isValid(long input) {
        return isValid(input, ValidationOptions.DEFAULT);
    }

    /** Check an integer with the supplied validation options. Null options are invalid. */
    public static boolean isValid(long input, ValidationOptions options) {
        return options != null && standardiseFormat(input).filter(digits -> valid(digits, options)).isPresent();
    }

    private static boolean isIdentifier(String identifier) {
        return identifier != null && IDENTIFIER.matcher(identifier).matches();
    }

    private static boolean isWhitespace(char character) {
        return Character.isWhitespace(character) || Character.isSpaceChar(character) || character == '\u0085';
    }

    private static boolean valid(String digits, ValidationOptions options) {
        Region region = NumberRange.classify(Long.parseLong(digits));
        if (options.forRegion() != null && region != options.forRegion()) {
            return false;
        }
        boolean chi = region == Region.SCOTLAND;
        if (chi && !validChiDate(digits)) {
            return false;
        }
        int checkDigit = digits.charAt(9) - '0';
        return checkDigit == mod11(digits) || (chi && options.checkMod10() && checkDigit == mod10(digits));
    }

    private static int mod11(String digits) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += (digits.charAt(i) - '0') * (10 - i);
        }
        return (11 - sum % 11) % 11;
    }

    private static int mod10(String digits) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            int digit = digits.charAt(i) - '0';
            int weighted = i % 2 == 0 ? digit * 2 : digit;
            sum += weighted > 9 ? weighted - 9 : weighted;
        }
        return (10 - sum % 10) % 10;
    }

    private static boolean validChiDate(String digits) {
        int day = Integer.parseInt(digits, 0, 2, 10);
        int month = Integer.parseInt(digits, 2, 4, 10);
        int shortYear = Integer.parseInt(digits, 4, 6, 10);
        int year = (shortYear <= 68 ? 2000 : 1900) + shortYear;
        try {
            LocalDate.of(year, month, day);
            return true;
        } catch (DateTimeException ignored) {
            return false;
        }
    }
}
