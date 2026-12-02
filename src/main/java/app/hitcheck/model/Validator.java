package app.hitcheck.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

public final class Validator {

    public static final List<String> X_VALUES = List.of("-4", "-3", "-2", "-1", "0", "1", "2", "3", "4");
    public static final List<String> R_VALUES = List.of("1", "1.5", "2", "2.5", "3");

    private static final BigDecimal X_MIN = new BigDecimal("-4");
    private static final BigDecimal X_MAX = new BigDecimal("4");
    private static final BigDecimal Y_MIN = new BigDecimal("-3");
    private static final BigDecimal Y_MAX = new BigDecimal("3");

    private static final Pattern NUMBER = Pattern.compile("^-?\\d{1,10}(\\.\\d{1,20})?$");

    public record Point(BigDecimal x, BigDecimal y, BigDecimal r, boolean fromCanvas) {
    }

    public static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }

    private Validator() {
    }

    public static Point validate(String[] xs, String[] ys, String[] rs, String source)
            throws ValidationException {
        boolean fromCanvas = "canvas".equals(source);

        BigDecimal x = parse(single(xs, "X"), "X");
        if (fromCanvas) {
            if (x.compareTo(X_MIN) < 0 || x.compareTo(X_MAX) > 0) {
                throw new ValidationException("X должен быть в [-4; 4]");
            }
        } else if (!contains(X_VALUES, x)) {
            throw new ValidationException("X должен быть одним из: " + String.join(", ", X_VALUES));
        }

        BigDecimal y = parse(single(ys, "Y"), "Y");
        if (y.compareTo(Y_MIN) <= 0 || y.compareTo(Y_MAX) >= 0) {
            throw new ValidationException("Y должен быть в интервале (-3; 3)");
        }

        BigDecimal r = parse(single(rs, "R"), "R");
        if (!contains(R_VALUES, r)) {
            throw new ValidationException("R должен быть одним из: " + String.join(", ", R_VALUES));
        }

        return new Point(x, y, r, fromCanvas);
    }

        public static String format(BigDecimal value) {
        if (value.signum() == 0) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    private static boolean contains(List<String> allowed, BigDecimal value) {
        return allowed.stream().anyMatch(a -> new BigDecimal(a).compareTo(value) == 0);
    }

    private static String single(String[] values, String name) throws ValidationException {
        if (values == null || values.length == 0) {
            throw new ValidationException("Не выбрано значение " + name);
        }
        if (values.length > 1) {
            throw new ValidationException("Для " + name + " нужно выбрать ровно одно значение");
        }
        return values[0];
    }

    private static BigDecimal parse(String raw, String name) throws ValidationException {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Не задано значение " + name);
        }
        String s = raw.trim().replace(',', '.');
        if (!NUMBER.matcher(s).matches()) {
            throw new ValidationException(name + " должен быть числом");
        }
        return new BigDecimal(s);
    }
}
