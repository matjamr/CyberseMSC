Password hashing: secure vs vulnerable (what, why, where, tests)

What was implemented
- Secure version (SecurePasswordHasher):
  - Uses Argon2 (argon2-jvm) for password hashing.
  - Supports a server-side PEPPER from EnvironmentContext key "PEPPER".
  - Clears sensitive char[] buffers (password, pepper, combined secret) in finally blocks.
  - Purpose-based cost parameters via EnvironmentContext key "PURPOSE":
    - interactive → m=4096, t=1, p=1
    - moderate → m=16384, t=2, p=1
    - sensitive → m=65536, t=2, p=1
    - default → m=47104, t=1, p=1 (backward-compatible default)
  - Validates password strength: length ≥ 12 and at least 3 of 4 classes (lower/upper/digit/symbol).
  - process() returns JSON with the produced hash and an inline verification check ("VALID"/"INVALID").
  - Code zeroization and Argon2 instance per call reduce sensitive state exposure.
- Vulnerable version (Vulnerable):
  - Uses fast MD5 hashing and returns a plain string like "Hashed (MD5): <hex>".
  - No pepper, no strength checks, no memory‑hard function, no JSON/verification.

Why this change
- Argon2 is memory‑hard and slows brute‑force attacks vs. MD5.
- A secret pepper protects against DB-only compromises.
- Clearing in-memory secrets reduces post-compromise forensics risk.
- Purpose-based tuning allows different security/latency profiles.
- Strength policy blocks trivially guessable passwords at the edge.

Where in the code
- Secure implementation: src/main/java/weak_hashing/SecurePasswordHasher.java
- Vulnerable implementation: src/main/java/weak_hashing/Vulnerable.java

How to verify (unit tests)
- src/test/java/weak_hashing/Comparison.java
  - secure_usesArgon2AndJson_withVerification_while_vulnerable_usesMD5String()
  - weak_password_is_rejected_by_secure_but_accepted_by_vulnerable()
  - pepper_changes_secure_hash_but_has_no_effect_on_vulnerable()
  - purpose_changes_secure_cost_parameters_but_not_applicable_to_vulnerable()
- src/test/java/weak_hashing/SecurePasswordHasherTest.java
  - hashPassword_ProducesArgon2Hash_AndVerifyPasses()
  - verifyPassword_FailsForWrongPassword()
  - process_ReturnsValidJsonWithValidStatus()
  - process_EmptyPassword_Throws()
  - hashAndVerify_WithPepper_Works()
  - purpose_AffectsCostParameters()
  - process_WeakPassword_Rejected()
- src/test/java/weak_hashing/VulnerableTest.java
  - when_known_input_then_returns_expected_md5_hex()
  - when_empty_input_then_returns_md5_of_empty_string()
  - when_two_different_inputs_then_hashes_differ()
  - when_null_input_then_throws_exception()