package weak_hashing;

import common.EnvironmentContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

public class VulnerableWeakHashingJamrozTest {

    private final Fixed_Weak_Hashing_Jamroz hasher = new Fixed_Weak_Hashing_Jamroz();
    private final EnvironmentContext dummyContext = key -> null;

    @Test
    void hashPassword_ProducesArgon2Hash_AndVerifyPasses() {
        String password = "Str0ngPass!2025"; // strong to satisfy validation when used in process()
        String hash = hasher.hashPassword(password);

        assertNotNull(hash, "Hash should not be null");
        assertTrue(hash.startsWith("$argon2"), "Hash should start with argon2 prefix");
        assertTrue(hasher.verifyPassword(password, hash), "Verification should succeed for correct password");
    }

    @Test
    void verifyPassword_FailsForWrongPassword() {
        String password = "CorrectHorseBattery1!";
        String hash = hasher.hashPassword(password);

        assertFalse(hasher.verifyPassword("WrongHorseBattery1!", hash), "Verification should fail for wrong password");
    }

    @Test
    void process_ReturnsValidJsonWithValidStatus() throws Exception {
        String password = "Str0ngPass!2025";
        String result = hasher.process(password, dummyContext);

        assertNotNull(result);
        assertTrue(result.contains("\"hash\":"), "Result JSON should contain 'hash' field");
        assertTrue(result.contains("\"verification_status\": \"VALID\""), "Result should indicate VALID status");
        assertTrue(result.contains("$argon2"), "Hash should be an Argon2 hash");
    }

    @Test
    void process_EmptyPassword_Throws() {
        Executable exec = () -> hasher.process("", dummyContext);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    void hashAndVerify_WithPepper_Works() {
        EnvironmentContext ctx = key -> {
            if ("PEPPER".equals(key)) return "super-secret-pepper";
            return null;
        };
        String password = "Str0ngPass!2025";
        String hash = hasher.hashPassword(password, ctx);
        assertTrue(hash.startsWith("$argon2"));
        assertTrue(hasher.verifyPassword(password, hash, ctx), "Verification should work with the same pepper");
        // Without pepper, verification should fail
        assertFalse(hasher.verifyPassword(password, hash), "Verification without pepper should fail");
    }

    @Test
    void purpose_AffectsCostParameters() {
        EnvironmentContext interactive = key -> {
            if ("PURPOSE".equals(key)) return "interactive";
            return null;
        };
        EnvironmentContext sensitive = key -> {
            if ("PURPOSE".equals(key)) return "sensitive";
            return null;
        };
        String password = "Str0ngPass!2025";
        String h1 = hasher.hashPassword(password, interactive);
        String h2 = hasher.hashPassword(password, sensitive);
        assertNotEquals(h1, h2, "Different purposes should lead to different hash encodings (different cost)");
        assertTrue(h1.contains("m=4096,t=1,p=1"), "Interactive purpose should use lightweight parameters");
        assertTrue(h2.contains("m=65536,t=2,p=1"), "Sensitive purpose should use stronger parameters");
    }

    @Test
    void process_WeakPassword_Rejected() {
        String weak = "letmein"; // too short and simple
        Executable exec = () -> hasher.process(weak, dummyContext);
        assertThrows(IllegalArgumentException.class, exec, "Weak passwords should be rejected");
    }
}
