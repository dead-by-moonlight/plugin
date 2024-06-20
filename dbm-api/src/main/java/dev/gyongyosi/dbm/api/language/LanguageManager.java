package dev.gyongyosi.dbm.api.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;
import dev.gyongyosi.dbm.api.interfaces.language.LanguageRecord;

import java.util.*;

public class LanguageManager {
    private static final Map<Locale, List<LanguageFile>> LANGUAGE_FILES = new HashMap<>();
    private static Locale primary;
    private static Locale secondary;

    private LanguageManager() {

    }

    public static Optional<String> getString(String path) {
        var primaryFiles = LANGUAGE_FILES.get(primary);
        if (primaryFiles != null) {
            for (LanguageFile lf : primaryFiles) {
                var optS = lf.getString(path);
                if (optS.isPresent()) {
                    return optS;
                }
            }
        }

        var secondaryFiles = LANGUAGE_FILES.get(secondary);
        if (secondaryFiles != null) {
            for (LanguageFile lf : secondaryFiles) {
                var optS = lf.getString(path);
                if (optS.isPresent()) {
                    return optS;
                }
            }
        }
        return Optional.empty();
    }

    public static String getString(String path, String defaultText) {
        Optional<String> s = getString(path);
        return s.orElse(defaultText);
    }

    public static String getString(String path, String defaultText, Object... args) {
        Optional<String> s = getString(path);
        var str = s.orElse(defaultText);
        return String.format(str, args);
    }

    public static String getString(LanguageRecord languageRecord) {
        Optional<String> s = getString(languageRecord.getPath());
        return s.orElse(languageRecord.getDefaultText());
    }

    public static String getString(LanguageRecord languageRecord, Object... args) {
        Optional<String> s = getString(languageRecord.getPath());
        var str = s.orElse(languageRecord.getDefaultText());
        return String.format(str, args);
    }

    public static String substituteToString(String string, Map<String, Object> parameters) {
        return substituteToLine(string, parameters);
    }

    public static String substituteToString(LanguageRecord languageRecord, Map<String, Object> parameters) {
        var s = getString(languageRecord.getPath()).orElse(languageRecord.getDefaultText());
        return substituteToLine(s, parameters);
    }

    /**
     * Substitutes variables into a string.
     *
     * @param line       The string.
     * @param parameters The parameters where the string represents the variable's identifier in the string list (without the curly brackets), and the integer represents the variable's value.
     * @return The string where the variables are substituted.
     */
    private static String substituteToLine(String line, Map<String, Object> parameters) {
        StringBuilder lineBuilder = new StringBuilder();
        boolean readingParameter = false;
        StringBuilder parBuilder = new StringBuilder();
        List<Character> operators = new ArrayList<>();
        List<Integer> nums = new ArrayList<>();
        StringBuilder numBuilder = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (c != '{' && !readingParameter) {
                lineBuilder.append(c);
            } else if (c == '{') {
                readingParameter = true;
            } else if (c != '}') {
                if (operators.isEmpty() && c != '+' && c != '-' && c != '*' && c != '/') {
                    parBuilder.append(c);
                } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                    operators.add(c);
                    if (!numBuilder.isEmpty()) {
                        nums.add(Integer.parseInt(numBuilder.toString()));
                        numBuilder.setLength(0);
                    }
                } else if (c == '0' || c == '1' || c == '2' || c == '3' || c == '4' || c == '5' || c == '6' || c == '7' || c == '8' || c == '9') {
                    numBuilder.append(c);
                }
            } else {
                readingParameter = false;
                String par = parBuilder.toString();
                if (!numBuilder.isEmpty()) {
                    nums.add(Integer.parseInt(numBuilder.toString()));
                    numBuilder.setLength(0);
                }
                if (parameters.containsKey(par)) {
                    Object parameter = parameters.get(par);
                    String insertable;
                    if (parameter instanceof Number n) {
                        double expr = calculateExpression(n.doubleValue(), operators, nums);
                        if (Math.ceil(expr) == Math.floor(expr)) {
                            insertable = String.valueOf((int) expr);
                        } else {
                            insertable = String.valueOf(expr);
                        }
                    } else {
                        insertable = parameter.toString();
                    }
                    lineBuilder.append(insertable);
                    parBuilder.setLength(0);
                    operators.clear();
                    nums.clear();
                }
            }
        }
        return lineBuilder.toString();
    }

    private static double calculateExpression(double parameter, List<Character> operators, List<Integer> numbers) {
        while (!operators.isEmpty() && !numbers.isEmpty()) {
            char op = operators.remove(0);
            int num = numbers.remove(0);
            switch (op) {
                case '+' -> parameter += num;
                case '-' -> parameter -= num;
                case '*' -> parameter *= num;
                case '/' -> parameter /= num;
                default -> throw new IllegalArgumentException("Operation for operand '" + op + "' is not defined.");
            }
        }
        return parameter;
    }

    public static void setPrimary(Locale locale) {
        primary = locale;
    }

    public static void setSecondary(Locale locale) {
        secondary = locale;
    }

    public static void addLanguageFile(LanguageFile languageFile) {
        var list = LANGUAGE_FILES.get(languageFile.getLanguage());
        if (list == null) {
            list = new ArrayList<>();
        }
        list.add(languageFile);
        LANGUAGE_FILES.put(languageFile.getLanguage(), list);
    }
}
