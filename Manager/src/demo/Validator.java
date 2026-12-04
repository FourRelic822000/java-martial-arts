package demo;

public class Validator {

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^\\d{9,12}$");
    }

    public static boolean hasComma(String s) {
        return s != null && s.contains(",");
    }
}
