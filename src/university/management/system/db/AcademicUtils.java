package university.management.system.db;

import java.util.regex.Pattern;

/**
 * Shared validation and academic calculation helpers.
 */
public final class AcademicUtils {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10,12}$");
    private static final Pattern AADHAR_PATTERN = Pattern.compile("^\\d{12}$");

    private AcademicUtils() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidAadhar(String aadhar) {
        return aadhar != null && AADHAR_PATTERN.matcher(aadhar.trim()).matches();
    }

    public static boolean isValidPercentage(String text) {
        try {
            double v = Double.parseDouble(text.trim());
            return v >= 0.0 && v <= 100.0;
        } catch (Exception e) {
            return false;
        }
    }

    public static Integer parseMark(String text) {
        try {
            int v = Integer.parseInt(text.trim());
            return (v >= 0 && v <= 100) ? v : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String calculateGrade(double percentage, boolean anyFail) {
        if (anyFail) {
            return "F";
        }
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B+";
        if (percentage >= 60) return "B";
        if (percentage >= 50) return "C";
        if (percentage >= 40) return "D";
        return "F";
    }

    public static String formatCurrency(double amount) {
        return String.format("Rs. %,.0f", amount);
    }

    public static String formatCurrency(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Rs. 0";
        }
        try {
            return formatCurrency(Double.parseDouble(raw.replaceAll("[^0-9.]", "")));
        } catch (NumberFormatException e) {
            return raw;
        }
    }
}
