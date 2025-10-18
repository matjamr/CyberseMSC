package weak_hashing;

import common.EnvironmentContext;
import common.VulnerabilityLogic;

import java.security.MessageDigest;

public class Vulnerable_Weak_Hashing_Jamroz implements VulnerabilityLogic {
    @Override
    public String process(String userInput, EnvironmentContext context) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(userInput.getBytes());

        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            hexString.append(String.format("%02x", b));
        }

        return "Hashed (MD5): " + hexString.toString();
    }
}
