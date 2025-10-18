package weak_hashing;

import common.EnvironmentContext;
import common.VulnerabilityLogic;
import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

import java.util.Arrays;

public class Fixed_Weak_Hashing_Jamroz implements VulnerabilityLogic {
    private static final int DEFAULT_MEMORY_KB = 47104;
    private static final int DEFAULT_ITERATIONS = 1;
    private static final int DEFAULT_PARALLELISM = 1;

    private static final String CTX_KEY_PEPPER = "PEPPER";
    private static final String CTX_KEY_PURPOSE = "PURPOSE";

    @Override
    public String process(String userInput, EnvironmentContext context) throws Exception {
        if (userInput == null || userInput.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        if (!isStrong(userInput)) {
            throw new IllegalArgumentException("Password does not meet strength requirements");
        }

        String hash = hashPassword(userInput, context);

        boolean isValid = verifyPassword(userInput, hash, context);

        return String.format(
                """
                        {
                          "hash": "%s",
                          "verification_status": "%s"
                        }
                        """,
                hash,
                isValid ? "VALID" : "INVALID"
        );
    }

    public String hashPassword(String password) {
        return hashPassword(password, null);
    }

    public String hashPassword(String password, EnvironmentContext context) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        Params params = resolveParams(context == null ? null : context.getString(CTX_KEY_PURPOSE));

        Argon2 argon2 = Argon2Factory.create();
        char[] pwd = password.toCharArray();
        char[] pepper = getPepperChars(context);
        char[] secret = null;
        try {
            secret = concat(pwd, pepper);
            return argon2.hash(
                    params.iterations,
                    params.memoryKb,
                    params.parallelism,
                    secret
            );
        } finally {
            clear(pwd);
            clear(pepper);
            clear(secret);
        }
    }

    public boolean verifyPassword(String password, String storedHash) {
        return verifyPassword(password, storedHash, null);
    }

    public boolean verifyPassword(String password, String storedHash, EnvironmentContext context) {
        if (password == null || storedHash == null) {
            return false;
        }
        Argon2 argon2 = Argon2Factory.create();
        char[] pwd = password.toCharArray();
        char[] pepper = getPepperChars(context);
        char[] secret = null;
        try {
            secret = concat(pwd, pepper);
            return argon2.verify(storedHash, secret);
        } finally {
            clear(pwd);
            clear(pepper);
            clear(secret);
        }
    }

    private static char[] getPepperChars(EnvironmentContext context) {
        if (context == null) return new char[0];
        String p = context.getString(CTX_KEY_PEPPER);
        return p == null ? new char[0] : p.toCharArray();
    }

    private static Params resolveParams(String purpose) {
        if (purpose == null) {
            return new Params(DEFAULT_MEMORY_KB, DEFAULT_ITERATIONS, DEFAULT_PARALLELISM);
        }
        String key = purpose.trim().toLowerCase();
        switch (key) {
            case "interactive":
                return new Params(4096, 1, 1);
            case "moderate":
                return new Params(16384, 2, 1);
            case "sensitive":
                return new Params(65536, 2, 1);
            default:
                return new Params(DEFAULT_MEMORY_KB, DEFAULT_ITERATIONS, DEFAULT_PARALLELISM);
        }
    }

    private static boolean isStrong(String password) {
        if (password.length() < 12) return false;
        boolean hasLower = false, hasUpper = false, hasDigit = false, hasSymbol = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSymbol = true;
        }
        int classes = 0;
        if (hasLower) classes++;
        if (hasUpper) classes++;
        if (hasDigit) classes++;
        if (hasSymbol) classes++;
        return classes >= 3;
    }

    private static char[] concat(char[] a, char[] b) {
        int al = a == null ? 0 : a.length;
        int bl = b == null ? 0 : b.length;
        char[] out = new char[al + bl];
        if (al > 0) System.arraycopy(a, 0, out, 0, al);
        if (bl > 0) System.arraycopy(b, 0, out, al, bl);
        return out;
    }

    private static void clear(char[] arr) {
        if (arr != null) Arrays.fill(arr, '\0');
    }

    private static class Params {
        final int memoryKb;
        final int iterations;
        final int parallelism;

        Params(int memoryKb, int iterations, int parallelism) {
            this.memoryKb = memoryKb;
            this.iterations = iterations;
            this.parallelism = parallelism;
        }
    }
}