// Mirrors the server's rule: a canonical decimal integer within the signed 64-bit range.
const CANONICAL = /^(0|-?[1-9][0-9]*)$/;
const MIN = -(2n ** 63n);
const MAX = 2n ** 63n - 1n;

/** Returns an error message, or null when the value is valid. */
export function validateValue(text) {
  if (text === '') return 'Enter a value to push.';
  if (!CANONICAL.test(text)) {
    return 'Use a whole number like 42 or -7 (no spaces, "+", leading zeros, decimals or "-0").';
  }
  const n = BigInt(text);
  if (n < MIN || n > MAX) {
    return 'Value is outside the signed 64-bit range (-9223372036854775808 to 9223372036854775807).';
  }
  return null;
}
