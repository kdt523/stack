package com.clinware.stack;

import java.util.regex.Pattern;

/** Parses the canonical decimal strings used for stack values in the API. */
final class StackValues {

    /** "0", or an optional minus followed by digits with no leading zero. Rejects "-0", "+1", "01", " 1". */
    private static final Pattern CANONICAL = Pattern.compile("0|-?[1-9][0-9]*");

    private StackValues() {
    }

    static long parse(String text) {
        if (text == null || !CANONICAL.matcher(text).matches()) {
            throw ApiException.invalidValue("Value must be a canonical decimal integer string, e.g. \"42\" or \"-7\"");
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw ApiException.invalidValue("Value is outside the signed 64-bit range");
        }
    }
}
