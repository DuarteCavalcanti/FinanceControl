package service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TransactionValues {
    public boolean isValidQuantity(String quantity) {
        int point = quantity.indexOf('.');
        if (point == -1) {
            return hasOnlyDigits(quantity);
        }

        // Algumas aplicações aceitam frações, como 0,05 ou 0,00000001.
        String whole = quantity.substring(0, point);
        String fraction = quantity.substring(point + 1);
        return hasOnlyDigits(whole) && hasOnlyDigits(fraction) && fraction.length() <= 8;
    }

    public double calculateTotal(String quantity, double price) {
        // Multiplicamos antes de arredondar para não perder centavos em compras fracionadas.
        BigDecimal units = new BigDecimal(quantity);
        BigDecimal total = units.multiply(BigDecimal.valueOf(price));
        return total.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    // Aceita tanto 25.000,50 quanto 25000.50. Um grupo de três dígitos indica milhar.
    public double parseAmount(String text) {
        String sign = "";
        if (!text.isEmpty() && (text.charAt(0) == '+' || text.charAt(0) == '-')) {
            sign = text.substring(0, 1);
            text = text.substring(1);
        }

        int decimal = text.indexOf(',');
        int dot = text.indexOf('.');
        if (decimal < 0 && dot >= 0 && text.indexOf('.', dot + 1) < 0) {
            int count = text.length() - dot - 1;
            if (count == 1 || count == 2) {
                decimal = dot;
            }
        }

        String wholePart = text;
        String fractionalPart = "";
        if (decimal >= 0) {
            wholePart = text.substring(0, decimal);
            String digits = text.substring(decimal + 1);
            if (digits.length() > 2 || !hasOnlyDigits(digits)) {
                throw new NumberFormatException();
            }
            fractionalPart = "." + digits;
        }
        return Double.parseDouble(sign + readWholePart(wholePart) + fractionalPart);
    }

    private String readWholePart(String text) {
        int dot = text.indexOf('.');
        if (dot < 0) {
            if (!hasOnlyDigits(text)) {
                throw new NumberFormatException();
            }
            return text;
        }

        String digits = text.substring(0, dot);
        if (digits.length() > 3 || !hasOnlyDigits(digits)) {
            throw new NumberFormatException();
        }

        int start = dot + 1;
        while (start <= text.length()) {
            int end = text.indexOf('.', start);
            if (end < 0) {
                end = text.length();
            }
            String group = text.substring(start, end);
            if (group.length() != 3 || !hasOnlyDigits(group)) {
                throw new NumberFormatException();
            }
            digits = digits + group;
            start = end + 1;
        }
        return digits;
    }

    private boolean hasOnlyDigits(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char digit = text.charAt(i);
            if (digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }
}
