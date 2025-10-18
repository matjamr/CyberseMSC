package cookie;

import common.EnvironmentContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VulnerableTest {

    private static class DummyContext implements EnvironmentContext {
        @Override
        public String getString(String key) { return null; }
    }

    @Test
    void when_processing_with_plain_session_id_then_returns_basic_set_cookie_without_security_flags() throws Exception {
        // Given
        Vulnerable_Secure_Cookie_Jamroz logic = new Vulnerable_Secure_Cookie_Jamroz();
        String sessionId = "ABC123";
        DummyContext context = new DummyContext();

        // When
        String header = logic.process(sessionId, context);

        // Then
        assertEquals("Set-Cookie: sessionId=" + sessionId, header);
        assertFalse(header.contains("; Secure"));
        assertFalse(header.contains("; HttpOnly"));
        assertFalse(header.contains("; SameSite="));
    }

    @Test
    void when_processing_then_header_starts_with_set_cookie_and_session_id() throws Exception {
        // Given
        Vulnerable_Secure_Cookie_Jamroz logic = new Vulnerable_Secure_Cookie_Jamroz();
        String sessionId = "ID-001";
        DummyContext context = new DummyContext();

        // When
        String header = logic.process(sessionId, context);

        // Then
        assertTrue(header.startsWith("Set-Cookie: sessionId="));
        assertTrue(header.endsWith(sessionId));
    }

    @Test
    void when_session_id_contains_special_chars_then_value_is_reflected_verbatim() throws Exception {
        // Given
        Vulnerable_Secure_Cookie_Jamroz logic = new Vulnerable_Secure_Cookie_Jamroz();
        String sessionId = "raw;value=1\r\nX: y";
        DummyContext context = new DummyContext();

        // When
        String header = logic.process(sessionId, context);

        // Then
        assertEquals("Set-Cookie: sessionId=" + sessionId, header);
    }

    @Test
    void when_multiple_calls_with_different_inputs_then_output_varies_accordingly() throws Exception {
        // Given
        Vulnerable_Secure_Cookie_Jamroz logic = new Vulnerable_Secure_Cookie_Jamroz();
        DummyContext context = new DummyContext();
        String id1 = "ONE";
        String id2 = "TWO";

        // When
        String h1 = logic.process(id1, context);
        String h2 = logic.process(id2, context);

        // Then
        assertNotEquals(h1, h2);
        assertEquals("Set-Cookie: sessionId=" + id1, h1);
        assertEquals("Set-Cookie: sessionId=" + id2, h2);
    }
}