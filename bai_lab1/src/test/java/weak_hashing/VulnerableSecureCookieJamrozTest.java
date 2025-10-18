package weak_hashing;

import common.EnvironmentContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VulnerableSecureCookieJamrozTest {

    private static class DummyContext implements EnvironmentContext {
        @Override
        public String getString(String key) { return null; }
    }

    @Test
    void when_known_input_then_returns_expected_md5_hex() throws Exception {
        // Given
        Vulnerable_Weak_Hashing_Jamroz logic = new Vulnerable_Weak_Hashing_Jamroz();
        String input = "password"; // MD5: 5f4dcc3b5aa765d61d8327deb882cf99
        DummyContext context = new DummyContext();

        // When
        String out = logic.process(input, context);

        // Then
        assertEquals("Hashed (MD5): 5f4dcc3b5aa765d61d8327deb882cf99", out);
    }

    @Test
    void when_empty_input_then_returns_md5_of_empty_string() throws Exception {
        // Given
        Vulnerable_Weak_Hashing_Jamroz logic = new Vulnerable_Weak_Hashing_Jamroz();
        String input = ""; // MD5("") = d41d8cd98f00b204e9800998ecf8427e
        DummyContext context = new DummyContext();

        // When
        String out = logic.process(input, context);

        // Then
        assertEquals("Hashed (MD5): d41d8cd98f00b204e9800998ecf8427e", out);
    }

    @Test
    void when_two_different_inputs_then_hashes_differ() throws Exception {
        // Given
        Vulnerable_Weak_Hashing_Jamroz logic = new Vulnerable_Weak_Hashing_Jamroz();
        DummyContext context = new DummyContext();

        // When
        String h1 = logic.process("ONE", context);
        String h2 = logic.process("TWO", context);

        // Then
        assertNotEquals(h1, h2);
        assertTrue(h1.startsWith("Hashed (MD5): "));
        assertTrue(h2.startsWith("Hashed (MD5): "));
    }

    @Test
    void when_null_input_then_throws_exception() {
        Vulnerable_Weak_Hashing_Jamroz logic = new Vulnerable_Weak_Hashing_Jamroz();
        DummyContext context = new DummyContext();
        assertThrows(NullPointerException.class, () -> logic.process(null, context));
    }
}
