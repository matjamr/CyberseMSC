package cookie;

import common.EnvironmentContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Comparison {

    private final Fixed_Secure_Cookie_Jamroz secure = new Fixed_Secure_Cookie_Jamroz();
    private final Vulnerable_Secure_Cookie_Jamroz vulnerable = new Vulnerable_Secure_Cookie_Jamroz();
    private final EnvironmentContext dummy = key -> null;

    @Test
    void secure_has_security_flags_where_vulnerable_does_not() throws Exception {
        String sessionId = "ABC123";
        // call package-private builder to keep same session id on both
        String secureHeader = secure.buildCookieHeader(sessionId);
        String vulnHeader = vulnerable.process(sessionId, dummy);

        assertTrue(secureHeader.startsWith("Set-Cookie: sessionId=" + sessionId));
        assertTrue(secureHeader.contains("; Secure"));
        assertTrue(secureHeader.contains("; HttpOnly"));
        assertTrue(secureHeader.contains("; SameSite=Strict"));
        assertTrue(secureHeader.contains("; Path=/"));
        assertTrue(secureHeader.contains("; Max-Age="));

        assertEquals("Set-Cookie: sessionId=" + sessionId, vulnHeader);
        assertFalse(vulnHeader.contains("; Secure"));
        assertFalse(vulnHeader.contains("; HttpOnly"));
        assertFalse(vulnHeader.contains("; SameSite="));
        assertFalse(vulnHeader.contains("; Path="));
        assertFalse(vulnHeader.contains("; Max-Age="));
    }

    @Test
    void secure_process_generates_new_session_id_while_vulnerable_reflects_input() throws Exception {
        String input = "USER-SUPPLIED";
        String secureHeader = secure.process(input, dummy);
        String vulnHeader = vulnerable.process(input, dummy);

        assertTrue(secureHeader.startsWith("Set-Cookie: sessionId="));
        assertTrue(secureHeader.contains("; Secure"));
        assertTrue(secureHeader.contains("; HttpOnly"));
        assertTrue(secureHeader.contains("; SameSite=Strict"));
        assertNotEquals("Set-Cookie: sessionId=" + input, secureHeader,
                "Secure should not reflect user input as session id");

        assertEquals("Set-Cookie: sessionId=" + input, vulnHeader,
                "Vulnerable reflects attacker-controlled session id");
    }

    @Test
    void vulnerable_reflects_special_chars_while_secure_still_sets_flags() throws Exception {
        String sessionId = "raw;value=1\r\nInjected: x";
        String secureHeader = secure.buildCookieHeader(sessionId);
        String vulnHeader = vulnerable.process(sessionId, dummy);

        assertTrue(secureHeader.contains("; Secure"));
        assertTrue(secureHeader.contains("; HttpOnly"));
        assertTrue(secureHeader.contains("; SameSite=Strict"));

        assertEquals("Set-Cookie: sessionId=" + sessionId, vulnHeader);
    }
}
