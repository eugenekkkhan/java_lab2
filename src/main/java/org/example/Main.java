package org.example;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите математическое выражение: ");
        String expression = scanner.nextLine();

        Map<String, Double> variables = new HashMap<>();
        Set<String> varNames = extractVariables(expression);

        for (String varName : varNames) {
            System.out.print("Введите значение для переменной '" + varName + "': ");
            while (!scanner.hasNextDouble()) {
                System.out.println("Ошибка! Введите число.");
                scanner.next();
            }
            variables.put(varName, scanner.nextDouble());
        }

        try {
            ExpressionEvaluator evaluator = new ExpressionEvaluator(expression, variables);
            double result = evaluator.evaluate();
            System.out.println("Результат: " + result);
        } catch (Exception e) {
            System.err.println("Ошибка при вычислении: " + e.getMessage());
        }
    }

    public static Set<String> extractVariables(String expression) {
        Set<String> variables = new LinkedHashSet<>();
        Pattern pattern = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*");
        Matcher matcher = pattern.matcher(expression);

        while (matcher.find()) {
            String name = matcher.group();
            if (!ExpressionEvaluator.isFunction(name)) {
                variables.add(name);
            }
        }
        return variables;
    }
}
