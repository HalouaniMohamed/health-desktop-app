package tools;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * The checks that the forms share.
 */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.%+-]+@([\\w-]+\\.)+[A-Za-z]{2,}$");
    public static final int MIN_PASSWORD_LENGTH = 8;

    private Validation() {
    }

    public static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    public static boolean isEmail(String text) {
        return text != null && EMAIL.matcher(text).matches();
    }

    public static boolean isLongEnoughPassword(String text) {
        return text != null && text.length() >= MIN_PASSWORD_LENGTH;
    }

    /**
     * Returns the price, or null when the text is not a price above zero with at
     * most 2 decimals.
     */
    public static BigDecimal parsePrice(String text) {
        try {
            BigDecimal price = new BigDecimal(text.trim().replace(',', '.'));
            return price.signum() > 0 && price.scale() <= 2 ? price : null;
        } catch (NumberFormatException | NullPointerException ex) {
            return null;
        }
    }

    /**
     * Returns the number, or null when the text is not a whole number of at least
     * the given minimum.
     */
    public static Integer parseInt(String text, int minimum) {
        try {
            int number = Integer.parseInt(text.trim());
            return number >= minimum ? number : null;
        } catch (NumberFormatException | NullPointerException ex) {
            return null;
        }
    }
}
