package com.clinware.stack;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Request body for POST /api/stack/push.
 * {@code value} is kept as a raw JSON node so we can reject numbers, booleans etc.:
 * binding it to a String would let Jackson silently coerce {@code 42} into {@code "42"}.
 */
public class PushRequest {
    public JsonNode value;
}
