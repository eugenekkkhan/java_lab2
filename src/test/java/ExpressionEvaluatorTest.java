import org.example.ExpressionEvaluator;
import org.example.Main;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ExpressionEvaluatorTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("Базовые арифметические операции")
    void testBasicArithmetic() {
        assertEquals(5.0, eval("2 + 3"), DELTA);
        assertEquals(1.0, eval("3 - 2"), DELTA);
        assertEquals(6.0, eval("2 * 3"), DELTA);
        assertEquals(2.5, eval("5 / 2"), DELTA);
        assertEquals(8.0, eval("2 ^ 3"), DELTA);
    }

    @Test
    @DisplayName("Приоритет операций")
    void testOperatorPrecedence() {
        assertEquals(14.0, eval("2 + 3 * 4"), DELTA);
        assertEquals(20.0, eval("(2 + 3) * 4"), DELTA);
        assertEquals(10.0, eval("2 * 3 + 4"), DELTA);
        assertEquals(1.0, eval("10 / 2 - 4"), DELTA);
    }

    @Test
    @DisplayName("Унарный минус и плюс")
    void testUnaryOperators() {
        assertEquals(-5.0, eval("-5"), DELTA);
        assertEquals(5.0, eval("+5"), DELTA);
        assertEquals(-3.0, eval("2 + -5"), DELTA);
        assertEquals(-8.0, eval("-(3 + 5)"), DELTA);
    }

    @Test
    @DisplayName("Вещественные числа")
    void testFloatingPoint() {
        assertEquals(0.5, eval("1 / 2"), DELTA);
        assertEquals(3.14, eval("3.14"), DELTA);
        assertEquals(6.28, eval("3.14 * 2"), DELTA);
    }

    @Test
    @DisplayName("Вложенные скобки")
    void testNestedParentheses() {
        assertEquals(14.0, eval("((2 + 3) * (4 - 2)) + 4"), DELTA);
        assertEquals(6.0, eval("(((6)))"), DELTA);
    }

    @Test
    @DisplayName("Переменные")
    void testVariables() {
        Map<String, Double> vars = new HashMap<>();
        vars.put("x", 10.0);
        vars.put("y", 5.0);

        assertEquals(15.0, new ExpressionEvaluator("x + y", vars).evaluate(), DELTA);
        assertEquals(50.0, new ExpressionEvaluator("x * y", vars).evaluate(), DELTA);
        assertEquals(100.0, new ExpressionEvaluator("x ^ 2", vars).evaluate(), DELTA);
        assertEquals(2.0, new ExpressionEvaluator("x / y", vars).evaluate(), DELTA);
    }

    @Test
    @DisplayName("Функция sin")
    void testSin() {
        assertEquals(0.0, eval("sin(0)"), DELTA);
        assertEquals(1.0, eval("sin(1.5707963267948966)"), DELTA);
        assertEquals(Math.sin(2.0), eval("sin(2)"), DELTA);
    }

    @Test
    @DisplayName("Функция cos")
    void testCos() {
        assertEquals(1.0, eval("cos(0)"), DELTA);
        assertEquals(Math.cos(1.0), eval("cos(1)"), DELTA);
    }

    @Test
    @DisplayName("Функция tan")
    void testTan() {
        assertEquals(0.0, eval("tan(0)"), DELTA);
        assertEquals(Math.tan(1.0), eval("tan(1)"), DELTA);
    }

    @Test
    @DisplayName("Функция sqrt")
    void testSqrt() {
        assertEquals(2.0, eval("sqrt(4)"), DELTA);
        assertEquals(3.0, eval("sqrt(9)"), DELTA);
        assertEquals(Math.sqrt(2.0), eval("sqrt(2)"), DELTA);
    }

    @Test
    @DisplayName("Функция abs")
    void testAbs() {
        assertEquals(5.0, eval("abs(-5)"), DELTA);
        assertEquals(5.0, eval("abs(5)"), DELTA);
        assertEquals(3.0, eval("abs(-3)"), DELTA);
    }

    @Test
    @DisplayName("Функция log")
    void testLog() {
        assertEquals(0.0, eval("log(1)"), DELTA);
        assertEquals(1.0, eval("log(2.718281828459045)"), DELTA);
        assertEquals(Math.log(10.0), eval("log(10)"), DELTA);
    }

    @Test
    @DisplayName("Функции ceil и floor")
    void testCeilFloor() {
        assertEquals(3.0, eval("ceil(2.1)"), DELTA);
        assertEquals(2.0, eval("floor(2.9)"), DELTA);
        assertEquals(-2.0, eval("ceil(-2.9)"), DELTA);
        assertEquals(-3.0, eval("floor(-2.1)"), DELTA);
    }

    @Test
    @DisplayName("Функции вместе с выражениями")
    void testFunctionsInExpressions() {
        assertEquals(Math.sqrt(4.0) + 1.0, eval("sqrt(4) + 1"), DELTA);
        assertEquals(Math.abs(-3.0) * 2.0, eval("abs(-3) * 2"), DELTA);

        Map<String, Double> vars = new HashMap<>();
        vars.put("x", 9.0);
        assertEquals(3.0, new ExpressionEvaluator("sqrt(x)", vars).evaluate(), DELTA);
    }

    @Test
    @DisplayName("Ошибка: незакрытая скобка")
    void testMissingClosingParen() {
        assertThrows(IllegalArgumentException.class, () -> eval("(2 + 3"));
        assertThrows(IllegalArgumentException.class, () -> eval("sin(2"));
    }

    @Test
    @DisplayName("Ошибка: лишняя закрывающая скобка")
    void testExtraClosingParen() {
        assertThrows(IllegalArgumentException.class, () -> eval("2 + 3)"));
    }

    @Test
    @DisplayName("Ошибка: неизвестный символ")
    void testUnknownSymbol() {
        assertThrows(IllegalArgumentException.class, () -> eval("2 & 3"));
        assertThrows(IllegalArgumentException.class, () -> eval("2 @ 3"));
    }

    @Test
    @DisplayName("Ошибка: неизвестная переменная")
    void testUnknownVariable() {
        assertThrows(IllegalArgumentException.class, () -> eval("x + 2"));
    }

    @Test
    @DisplayName("Ошибка: неизвестная функция")
    void testUnknownFunction() {
        assertThrows(IllegalArgumentException.class, () -> eval("foo(2)"));
    }

    @Test
    @DisplayName("Ошибка: деление на ноль")
    void testDivisionByZero() {
        assertThrows(ArithmeticException.class, () -> eval("1 / 0"));
    }

    @Test
    @DisplayName("Ошибка: корень из отрицательного числа")
    void testSqrtNegative() {
        assertThrows(ArithmeticException.class, () -> eval("sqrt(-1)"));
    }

    @Test
    @DisplayName("Ошибка: логарифм от нуля или отрицательного числа")
    void testLogNonPositive() {
        assertThrows(ArithmeticException.class, () -> eval("log(0)"));
        assertThrows(ArithmeticException.class, () -> eval("log(-1)"));
    }

    @Test
    @DisplayName("Извлечение переменных без функций")
    void testExtractVariables() {
        Set<String> vars = Main.extractVariables("x + sin(y) * cos(z)");
        assertTrue(vars.contains("x"));
        assertTrue(vars.contains("y"));
        assertTrue(vars.contains("z"));
        assertFalse(vars.contains("sin"));
        assertFalse(vars.contains("cos"));
    }

    @Test
    @DisplayName("Извлечение переменных: нет переменных в выражении с функциями")
    void testExtractVariablesNoVars() {
        Set<String> vars = Main.extractVariables("sin(1) + cos(2)");
        assertTrue(vars.isEmpty());
    }

    private double eval(String expression) {
        return new ExpressionEvaluator(expression, new HashMap<>()).evaluate();
    }
}
