package weak_hashing;

import common.EnvironmentContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Comparison {

    private final Fixed_Weak_Hashing_Jamroz secure = new Fixed_Weak_Hashing_Jamroz();
    private final Vulnerable_Weak_Hashing_Jamroz vulnerable = new Vulnerable_Weak_Hashing_Jamroz();

    private final EnvironmentContext dummy = key -> null;

    @Test
    void secure_usesArgon2AndJson_withVerification_while_vulnerable_usesMD5String() throws Exception {
        String strong = "Str0ngPass!2025";

        String secureResult = secure.process(strong, dummy);
        String vulnerableResult = vulnerable.process(strong, dummy);

        assertTrue(secureResult.contains("\"hash\":"), "Secure output should be JSON containing 'hash'");
        assertTrue(secureResult.contains("$argon2"), "Secure should use Argon2 hash");
        assertTrue(secureResult.contains("\"verification_status\": \"VALID\""), "Secure should verify to VALID");

        assertTrue(vulnerableResult.startsWith("Hashed (MD5): "), "Vulnerable uses plain MD5 string output");
        assertFalse(vulnerableResult.contains("$argon2"), "Vulnerable output must not contain Argon2");
    }

    @Test
    void weak_password_is_rejected_by_secure_but_accepted_by_vulnerable() throws Exception {
        String weak = "password"; // classic weak password

        assertThrows(IllegalArgumentException.class, () -> secure.process(weak, dummy),
                "Secure should reject weak passwords");

        String vulnerableResult = vulnerable.process(weak, dummy);
        assertEquals("Hashed (MD5): 5f4dcc3b5aa765d61d8327deb882cf99", vulnerableResult,
                "Vulnerable happily hashes weak passwords with MD5");
    }

    @Test
    void pepper_changes_secure_hash_but_has_no_effect_on_vulnerable() throws Exception {
        String strong = "Str0ngPass!2025";
        EnvironmentContext withPepper = key -> "PEPPER".equals(key) ? "super-secret-pepper" : null;

        String secureHashNoPepper = secure.hashPassword(strong, dummy);
        String secureHashWithPepper = secure.hashPassword(strong, withPepper);

        assertNotEquals(secureHashNoPepper, secureHashWithPepper, "Pepper should change secure hash");

        String vulnNoPepper = vulnerable.process(strong, dummy);
        String vulnWithPepper = vulnerable.process(strong, withPepper);
        assertEquals(vulnNoPepper, vulnWithPepper, "Vulnerable ignores environment and pepper");
    }

    @Test
    void purpose_changes_secure_cost_parameters_but_not_applicable_to_vulnerable() {
        String strong = "Str0ngPass!2025";
        EnvironmentContext interactive = key -> "PURPOSE".equals(key) ? "interactive" : null;
        EnvironmentContext sensitive = key -> "PURPOSE".equals(key) ? "sensitive" : null;

        String hInteractive = secure.hashPassword(strong, interactive);
        String hSensitive = secure.hashPassword(strong, sensitive);

        assertTrue(hInteractive.contains("m=4096,t=1,p=1"));
        assertTrue(hSensitive.contains("m=65536,t=2,p=1"));
    }
}
