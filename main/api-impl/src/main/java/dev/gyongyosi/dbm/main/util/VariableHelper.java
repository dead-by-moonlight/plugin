package dev.gyongyosi.dbm.main.util;

public class VariableHelper {
    private VariableHelper() {

    }

    public static Object convertVariableValue(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e1) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e2) {
                return value;
            }
        }
    }
}
