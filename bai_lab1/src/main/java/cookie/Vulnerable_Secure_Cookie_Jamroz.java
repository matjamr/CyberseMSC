package cookie;

import common.EnvironmentContext;
import common.VulnerabilityLogic;

public class Vulnerable_Secure_Cookie_Jamroz implements VulnerabilityLogic {
    @Override
    public String process(String userInput, EnvironmentContext context) throws Exception {
        String sessionId = userInput;
        String cookieHeader = "Set-Cookie: sessionId=" + sessionId;
        return cookieHeader;
    }
}
