public class PasswordUtils {
    // Validate password strength. Returns null if OK, otherwise an error message.
    public static String validatePassword(String password) {
        if (password == null) return "Password cannot be null";
        if (password.length() < 8) return "Password must be at least 8 characters";
        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        if (!hasUpper) return "Password must include at least one uppercase letter";
        if (!hasLower) return "Password must include at least one lowercase letter";
        if (!hasDigit) return "Password must include at least one digit";
        // special char optional; encourage but don't require
        return null;
    }
}
