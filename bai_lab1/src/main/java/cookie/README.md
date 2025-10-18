Cookie: secure vs vulnerable (what, why, where, tests)

What was implemented
- Secure version (SecureCookieFlags):
  - Generates a fresh random session ID (UUID) instead of reflecting user input.
  - Sets modern security attributes on the cookie: Secure, HttpOnly, SameSite=Strict, Path=/, Max-Age=1800.
- Vulnerable version (Vulnerable):
  - Reflects the attacker-controlled session ID directly into the Set-Cookie header.
  - Does not set any security attributes.

Why this change
- Secure: ensures transport confidentiality (Secure), mitigates XSS cookie theft (HttpOnly), reduces CSRF risk (SameSite=Strict), scopes the cookie to the site root (Path=/), and limits lifetime (Max-Age=1800). Generating a new session ID prevents session fixation.
- Vulnerable (for demonstration): shows common mistakes and their impact in tests.

Where in the code
- Secure implementation: src/main/java/cookie/SecureCookieFlags.java
- Vulnerable implementation: src/main/java/cookie/Vulnerable.java

How to verify (unit tests)
- src/test/java/cookie/Comparison.java
  - secure_has_security_flags_where_vulnerable_does_not()
  - secure_process_generates_new_session_id_while_vulnerable_reflects_input()
  - vulnerable_reflects_special_chars_while_secure_still_sets_flags()
- src/test/java/cookie/SecureCookieFlagsTest.java
  - when_building_cookie_header_with_session_id_then_returns_all_security_flags_in_stable_order()
  - when_processing_request_then_includes_session_id_and_all_security_flags()
  - when_parsing_max_age_then_value_equals_1800()
  - when_building_cookie_header_then_secure_and_http_only_present_exactly_once()
  - when_using_vulnerable_implementation_then_security_flags_are_missing()
- src/test/java/cookie/VulnerableTest.java
  - when_processing_with_plain_session_id_then_returns_basic_set_cookie_without_security_flags()
  - when_processing_then_header_starts_with_set_cookie_and_session_id()
  - when_session_id_contains_special_chars_then_value_is_reflected_verbatim()
  - when_multiple_calls_with_different_inputs_then_output_varies_accordingly()

Example (secure)
Set-Cookie: sessionId=<uuid>; Secure; HttpOnly; SameSite=Strict; Path=/; Max-Age=1800
