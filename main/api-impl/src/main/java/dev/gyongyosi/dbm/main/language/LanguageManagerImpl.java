package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageRecord;

import java.text.DecimalFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LanguageManagerImpl implements LanguageManager {
    private static final Map<Locale, List<LanguageFile>> LANGUAGE_FILES = new HashMap<>();
    private static Locale primary;
    private static Locale secondary;

    @Override
    public Optional<String> getString(String path) {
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

    @Override
    public String getString(String path, String defaultText) {
        Optional<String> s = getString(path);
        return s.orElse(defaultText);
    }

    @Override
    public String getString(String path, String defaultText, Object... args) {
        Optional<String> s = getString(path);
        var str = s.orElse(defaultText);
        return String.format(str, args);
    }

    @Override
    public String getString(LanguageRecord languageRecord) {
        Optional<String> s = getString(languageRecord.getPath());
        return s.orElse(languageRecord.getDefaultText());
    }

    @Override
    public String getString(LanguageRecord languageRecord, Object... args) {
        Optional<String> s = getString(languageRecord.getPath());
        var str = s.orElse(languageRecord.getDefaultText());
        return String.format(str, args);
    }

    @Override
    public String substituteToString(String string, Map<String, Object> parameters) {
        return substituteToLine(string, parameters);
    }

    @Override
    public String substituteToString(LanguageRecord languageRecord, Map<String, Object> parameters) {
        var s = getString(languageRecord.getPath()).orElse(languageRecord.getDefaultText());
        return substituteToLine(s, parameters);
    }

    /**
     * Substitutes variables into a string.
     *
     * @param line         The string.
     * @param parameterMap The parameters where the string represents the variable's identifier in the string list (without the curly brackets), and the integer represents the variable's value.
     * @return The string where the variables are substituted.
     */
    private static String substituteToLine(String line, Map<String, Object> parameterMap) {
        // Regular expression to find all expressions within curly brackets
        Pattern pattern = Pattern.compile("\\{([^{}]+)}");
        Matcher matcher = pattern.matcher(line);

        StringBuffer resultString = new StringBuffer();
        DecimalFormat df = new DecimalFormat("#.##");

        while (matcher.find()) {
            String expression = matcher.group(1);
            // Replace keys in the expression with their corresponding values
            for (Map.Entry<String, Object> entry : parameterMap.entrySet()) {
                expression = expression.replace(entry.getKey(), entry.getValue().toString());
            }
            try {
                // Evaluate the expression
                double result = evaluateExpression(expression);
                String formattedResult = df.format(result);
                matcher.appendReplacement(resultString, formattedResult);
            } catch (Exception e) {
                throw new RuntimeException("Error evaluating expression: " + expression, e);
            }
        }
        matcher.appendTail(resultString);

        return resultString.toString();
    }

    private static double evaluateExpression(String expression) {
        // Remove spaces from the expression
        expression = expression.replaceAll("\\s+", "");
        return evaluate(expression);
    }

    private static double evaluate(String expression) {
        char[] tokens = expression.toCharArray();

        // Stack for numbers: 'values'
        Stack<Double> values = new Stack<>();

        // Stack for Operators: 'ops'
        Stack<Character> ops = new Stack<>();

        for (int i = 0; i < tokens.length; i++) {
            // Current token is a whitespace, skip it
            if (tokens[i] == ' ')
                continue;

            // Current token is a number, push it to stack for numbers
            if (tokens[i] >= '0' && tokens[i] <= '9') {
                StringBuffer sbuf = new StringBuffer();
                // There may be more than one digit in number
                while (i < tokens.length && (tokens[i] >= '0' && tokens[i] <= '9' || tokens[i] == '.'))
                    sbuf.append(tokens[i++]);
                values.push(Double.parseDouble(sbuf.toString()));
                i--; // since the for loop also increases the i, we decrease it back
            }

            // Current token is an opening brace, push it to 'ops'
            else if (tokens[i] == '(')
                ops.push(tokens[i]);

                // Closing brace encountered, solve entire brace
            else if (tokens[i] == ')') {
                while (ops.peek() != '(')
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                ops.pop();
            }

            // Current token is an operator.
            else if (tokens[i] == '+' || tokens[i] == '-' || tokens[i] == '*' || tokens[i] == '/') {
                // While top of 'ops' has same or greater precedence to current token,
                // which is an operator. Apply operator on top of 'ops' to top two elements in values stack
                while (!ops.empty() && hasPrecedence(tokens[i], ops.peek()))
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));

                // Push current token to 'ops'.
                ops.push(tokens[i]);
            }
        }

        // Entire expression has been parsed at this point, apply remaining ops to remaining values
        while (!ops.empty())
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));

        // Top of 'values' contains result, return it
        return values.pop();
    }

    // Returns true if 'op2' has higher or same precedence as 'op1', otherwise returns false.
    private static boolean hasPrecedence(char op1, char op2) {
        if (op2 == '(' || op2 == ')')
            return false;
        if ((op1 == '*' || op1 == '/') && (op2 == '+' || op2 == '-'))
            return false;
        return true;
    }

    // A utility method to apply an operator 'op' on operands 'a' and 'b'. Return the result.
    private static double applyOp(char op, double b, double a) {
        switch (op) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0)
                    throw new UnsupportedOperationException("Cannot divide by zero");
                return a / b;
        }
        return 0;
    }

    public static void setPrimary(Locale locale) {
        primary = locale;
    }

    public static void setSecondary(Locale locale) {
        secondary = locale;
    }

    public void addLanguageFile(LanguageFile languageFile) {
        var list = LANGUAGE_FILES.get(languageFile.getLanguage());
        if (list == null) {
            list = new ArrayList<>();
        }
        list.add(languageFile);
        LANGUAGE_FILES.put(languageFile.getLanguage(), list);
    }
}
