package dev.gyongyosi.dbm.api.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LanguageManager {
    private static final List<LanguageFile> languageFiles = new ArrayList<>();
    private static String primary, secondary;

    public static Optional<String> getString(String path) {
        List<LanguageFile> primaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(primary)).toList();
        for (LanguageFile lf : primaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getString(path).get());
            }
        }

        List<LanguageFile> secondaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(secondary)).toList();
        for (LanguageFile lf : secondaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getString(path).get());
            }
        }

        return Optional.empty();
    }

    public static Optional<List<String>> getStringList(String path) {
        List<LanguageFile> primaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(primary)).toList();
        for (LanguageFile lf : primaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getStringList(path).get());
            }
        }

        List<LanguageFile> secondaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(secondary)).toList();
        for (LanguageFile lf : secondaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getStringList(path).get());
            }
        }

        return Optional.empty();
    }

    public static String getString(String path, String defaultText) {
        Optional<String> s = getString(path);
        return s.orElse(defaultText);
    }

    public static List<String> getStringList(String path, List<String> defaultTextList) {
        Optional<List<String>> s = getStringList(path);
        return s.orElse(defaultTextList);
    }

    public static Optional<String> substituteToString(String path, Map<String, Object> parameters) {
        Optional<String> s = getString(path);
        return s.map(value -> substituteToLine(value, parameters));
    }

    /**
     * Substitutes variables into a list of strings.
     * @param path The path of the string list.
     * @param parameters The parameters where the string represents the variable's identifier in the string list (without the curly brackets), and the integer represents the variable's value.
     * @return List of strings where the variables are substituted.
     */
    public static Optional<List<String>> substituteToStringList(String path, Map<String, Object> parameters){
        Optional<List<String>> s = getStringList(path);
        return s.map(strings -> strings.stream().map(str -> substituteToLine(str, parameters)).toList());

    }

    /**
     * Substitutes variables into a string.
     * @param line The string.
     * @param parameters The parameters where the string represents the variable's identifier in the string list (without the curly brackets), and the integer represents the variable's value.
     * @return The string where the variables are substituted.
     */
    private static String substituteToLine(String line, Map<String, Object> parameters){
        StringBuilder lineBuilder = new StringBuilder();
        boolean readingParameter = false;
        StringBuilder parBuilder = new StringBuilder();
        List<Character> operators = new ArrayList<>();
        List<Integer> nums = new ArrayList<>();
        StringBuilder numBuilder = new StringBuilder();
        for (char c : line.toCharArray()){
            if (c != '{' && !readingParameter) {
                lineBuilder.append(c);
            }
            else if (c == '{'){
                readingParameter = true;
            }
            else if (c != '}') {
                if (operators.isEmpty() && c != '+' && c != '-' && c != '*' && c != '/') {
                    parBuilder.append(c);
                } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                    operators.add(c);
                    if (numBuilder.length() != 0) {
                        nums.add(Integer.parseInt(numBuilder.toString()));
                        numBuilder.setLength(0);
                    }
                } else if (c == '0' || c == '1' || c == '2' || c == '3' || c == '4' || c == '5' || c == '6' || c == '7' || c == '8' || c == '9') {
                    numBuilder.append(c);
                }
            }
            else {
                readingParameter = false;
                String par = parBuilder.toString();
                if (numBuilder.length() != 0) {
                    nums.add(Integer.parseInt(numBuilder.toString()));
                    numBuilder.setLength(0);
                }
                if (parameters.containsKey(par)){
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

    private static double calculateExpression(double parameter, List<Character> operators, List<Integer> numbers){
        while (!operators.isEmpty() && !numbers.isEmpty()){
            char op = operators.remove(0);
            int num = numbers.remove(0);
            switch (op){
                case '+':
                    parameter += num;
                    break;
                case '-':
                    parameter -= num;
                    break;
                case '*':
                    parameter *= num;
                    break;
                case '/':
                    parameter /= num;
                    break;
            }
        }
        return parameter;
    }

    /**
     * Converts a list of string to one long string with \n inserted after every element of the list.
     * @param list The text list
     * @return The string containing \n characters.
     */
    public static String convertListToMultilineString(List<String> list){
        StringBuilder sb = new StringBuilder();
        for(String line : list){
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    public static void setPrimary(String language) {
        primary = language;
    }

    public static void setSecondary(String language) {
        secondary = language;
    }

    public static void addLanguageFile(LanguageFile languageFile) {
        languageFiles.add(languageFile);
    }
}
