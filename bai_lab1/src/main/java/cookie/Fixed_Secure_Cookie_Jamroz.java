package cookie;

import common.EnvironmentContext;
import common.VulnerabilityLogic;

import java.util.UUID;

public class Fixed_Secure_Cookie_Jamroz implements VulnerabilityLogic {

    private static final String COOKIE_HEADER_TEMPLATE = "Set-Cookie: sessionId=%s";

    @Override
    public String process(String userInput, EnvironmentContext context) throws Exception {
        String sessionId = UUID.randomUUID().toString();
        return buildCookieHeader(sessionId);
    }

    String buildCookieHeader(String sessionId) {
        StringBuilder cookieBuilder = new StringBuilder();
        cookieBuilder.append(COOKIE_HEADER_TEMPLATE.formatted(sessionId));

        cookieBuilder.append("; Secure");
        cookieBuilder.append("; HttpOnly");
        cookieBuilder.append("; SameSite=Strict");

        cookieBuilder.append("; Path=/");
        cookieBuilder.append("; Max-Age=1800");
        return cookieBuilder.toString();
    }
}