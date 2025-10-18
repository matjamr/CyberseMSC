package cookie;

import common.EnvironmentContext;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FixedSecureCookieJamrozTest {

    private static class DummyContext implements EnvironmentContext {
        @Override
        public String getString(String key) { return null; }
    }

    @Test
    void when_building_cookie_header_with_session_id_then_returns_all_security_flags_in_stable_order() {
        // Given
        Fixed_Secure_Cookie_Jamroz logic = new Fixed_Secure_Cookie_Jamroz();
        String sessionId = "TEST_ID";

        // When
        String header = logic.buildCookieHeader(sessionId);

        // Then
        assertEquals(
                "Set-Cookie: sessionId=TEST_ID; Secure; HttpOnly; SameSite=Strict; Path=/; Max-Age=1800",
                header
        );
    }

    @Test
    void when_processing_request_then_includes_session_id_and_all_security_flags() throws Exception {
        // Given
        Fixed_Secure_Cookie_Jamroz logic = new Fixed_Secure_Cookie_Jamroz();
        DummyContext context = new DummyContext();

        // When
        String header = logic.process(null, context);

        // Then
        assertNotNull(header);
        assertTrue(header.startsWith("Set-Cookie: sessionId="), "Header should start with Set-Cookie and sessionId");
        assertTrue(header.contains("; Secure"), "Header should contain Secure flag");
        assertTrue(header.contains("; HttpOnly"), "Header should contain HttpOnly flag");
        assertTrue(header.contains("; SameSite=Strict"), "Header should contain SameSite=Strict flag");
        assertTrue(header.contains("; Path=/"), "Header should contain Path=/");
        assertTrue(header.contains("; Max-Age=1800"), "Header should contain Max-Age=1800");
    }

    @Test
    void when_parsing_max_age_then_value_equals_1800() {
        // Given
        Fixed_Secure_Cookie_Jamroz logic = new Fixed_Secure_Cookie_Jamroz();
        String sessionId = "X";

        // When
        String header = logic.buildCookieHeader(sessionId);
        String[] parts = header.split("; ");
        String maxAgePart = null; // find Max-Age attribute
        for (String part : parts) {
            if (part.startsWith("Max-Age=")) {
                maxAgePart = part;
                break;
            }
        }

        // Then
        assertNotNull(maxAgePart, "Max-Age attribute should be present");
        String value = maxAgePart.substring("Max-Age=".length());
        assertDoesNotThrow(() -> Integer.parseInt(value), "Max-Age should be an integer");
        assertEquals(1800, Integer.parseInt(value), "Max-Age should be 1800 seconds");
    }

    @Test
    void when_building_cookie_header_then_secure_and_http_only_present_exactly_once() {
        // Given
        Fixed_Secure_Cookie_Jamroz logic = new Fixed_Secure_Cookie_Jamroz();
        String sessionId = "Y";

        // When
        String header = logic.buildCookieHeader(sessionId);
        int secureCount = countOccurrences(header, "; Secure");
        int httpOnlyCount = countOccurrences(header, "; HttpOnly");

        // Then
        assertEquals(1, secureCount, "Secure flag should appear exactly once");
        assertEquals(1, httpOnlyCount, "HttpOnly flag should appear exactly once");
    }

    @Test
    void when_using_vulnerable_implementation_then_security_flags_are_missing() throws Exception {
        // Given
        Vulnerable_Secure_Cookie_Jamroz vuln = new Vulnerable_Secure_Cookie_Jamroz();
        DummyContext context = new DummyContext();
        String sessionId = "VID";

        // When
        String header = vuln.process(sessionId, context);

        // Then
        assertFalse(header.contains("; Secure"));
        assertFalse(header.contains("; HttpOnly"));
        assertFalse(header.contains("; SameSite="));
    }

    private static int countOccurrences(String text, String token) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(token, idx)) != -1) {
            count++;
            idx += token.length();
        }
        return count;
    }
}
