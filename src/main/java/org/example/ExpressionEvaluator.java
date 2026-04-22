package org.example;

import java.util.Map;
import java.util.Set;

public class ExpressionEvaluator {
    private static final Set<String> FUNCTIONS = Set.of(
            "sin", "cos", "tan", "sqrt", "abs", "log", "ceil", "floor"
    );

    private final String expression;
    private final Map<String, Double> variables;
    private int pos = -1;
    private int ch;

    public ExpressionEvaluator(String expression, Map<String, Double> variables) {
        this.expression = expression;
        this.variables = variables;
    }

    public static boolean isFunction(String name) {
        return FUNCTIONS.contains(name);
    }

    public double evaluate() {
        nextChar();
        double result = parseExpression();
        while (ch == ' ') nextChar();
        if (pos < expression.length()) {
            throw new IllegalArgumentException("Ошибка синтаксиса на символе: " + (char) ch);
        }
        return result;
    }

    private void nextChar() {
        ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
    }

    private boolean match(int expected) {
        while (ch == ' ') nextChar();
        if (ch == expected) {
            nextChar();
            return true;
        }
        return false;
    }

    private double parseExpression() {
        double x = parseTerm();
        for (;;) {
            if (match('+')) x += parseTerm();
            else if (match('-')) x -= parseTerm();
            else return x;
        }
    }

    private double parseTerm() {
        double x = parseFactor();
        for (;;) {
            if (match('*')) x *= parseFactor();
            else if (match('/')) {
                double divisor = parseFactor();
                if (divisor == 0) throw new ArithmeticException("Деление на ноль");
                x /= divisor;
            } else return x;
        }
    }

    private double parseFactor() {
        if (match('+')) return parseFactor();
        if (match('-')) return -parseFactor();

        double x;
        int startPos = this.pos;

        if (match('(')) {
            x = parseExpression();
            if (!match(')')) throw new IllegalArgumentException("Пропущена закрывающая скобка");
        } else if ((ch >= '0' && ch <= '9') || ch == '.') {
            while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
            String numStr = expression.substring(startPos, this.pos);
            try {
                x = Double.parseDouble(numStr);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Некорректное число: " + numStr);
            }
        } else if (ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' || ch == '_') {
            while (ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' || ch >= '0' && ch <= '9' || ch == '_') nextChar();
            String name = expression.substring(startPos, this.pos);
            while (ch == ' ') nextChar();
            if (ch == '(') {
                if (!FUNCTIONS.contains(name)) {
                    throw new IllegalArgumentException("Неизвестная функция: " + name);
                }
                match('(');
                double arg = parseExpression();
                if (!match(')')) throw new IllegalArgumentException("Пропущена закрывающая скобка");
                x = applyFunction(name, arg);
            } else {
                if (!variables.containsKey(name)) {
                    throw new IllegalArgumentException("Неизвестная переменная: " + name);
                }
                x = variables.get(name);
            }
        } else {
            throw new IllegalArgumentException("Неожиданный символ: " + (char) ch);
        }

        if (match('^')) x = Math.pow(x, parseFactor());
        return x;
    }

    private double applyFunction(String name, double arg) {
        return switch (name) {
            case "sin" -> Math.sin(arg);
            case "cos" -> Math.cos(arg);
            case "tan" -> Math.tan(arg);
            case "sqrt" -> {
                if (arg < 0) throw new ArithmeticException("Корень из отрицательного числа");
                yield Math.sqrt(arg);
            }
            case "abs" -> Math.abs(arg);
            case "log" -> {
                if (arg <= 0) throw new ArithmeticException("Логарифм неположительного числа");
                yield Math.log(arg);
            }
            case "ceil" -> Math.ceil(arg);
            case "floor" -> Math.floor(arg);
            default -> throw new IllegalArgumentException("Неизвестная функция: " + name);
        };
    }
}
