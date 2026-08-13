package com.example.coolcalc;

/**
 * A small recursive-descent evaluator supporting + - * / %, decimals and parentheses.
 * Good enough for a calculator UI demo; not a general purpose math parser.
 */
public class ExpressionEvaluator {

    private final String expr;
    private int pos = -1;
    private int ch;

    public ExpressionEvaluator(String expression) {
        // Normalize display symbols to parseable ones
        this.expr = expression
                .replace('×', '*')
                .replace('÷', '/')
                .replace('−', '-');
    }

    public static double evaluate(String expression) throws ArithmeticException {
        return new ExpressionEvaluator(expression).parse();
    }

    private void nextChar() {
        ch = (++pos < expr.length()) ? expr.charAt(pos) : -1;
    }

    private boolean eat(int charToEat) {
        if (ch == ' ') {
            do {
                nextChar();
            } while (ch == ' ');
        }
        if (ch == charToEat) {
            nextChar();
            return true;
        }
        return false;
    }

    private double parse() {
        nextChar();
        double x = parseExpression();
        if (pos < expr.length()) {
            throw new ArithmeticException("Unexpected character: " + (char) ch);
        }
        return x;
    }

    // Grammar:
    // expression = term | expression `+` term | expression `-` term
    // term = factor | term `*` factor | term `/` factor | term `%` factor
    // factor = `+` factor | `-` factor | `(` expression `)` | number

    private double parseExpression() {
        double x = parseTerm();
        while (true) {
            if (eat('+')) x += parseTerm();
            else if (eat('-')) x -= parseTerm();
            else return x;
        }
    }

    private double parseTerm() {
        double x = parseFactor();
        while (true) {
            if (eat('*')) x *= parseFactor();
            else if (eat('/')) {
                double denom = parseFactor();
                if (denom == 0) throw new ArithmeticException("Division by zero");
                x /= denom;
            } else if (eat('%')) x %= parseFactor();
            else return x;
        }
    }

    private double parseFactor() {
        if (eat('+')) return parseFactor();
        if (eat('-')) return -parseFactor();

        double x;
        int startPos = pos;
        if (eat('(')) {
            x = parseExpression();
            eat(')');
        } else if ((ch >= '0' && ch <= '9') || ch == '.') {
            while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
            x = Double.parseDouble(expr.substring(startPos, pos));
        } else {
            throw new ArithmeticException("Unexpected character: " + (char) ch);
        }
        return x;
    }
}
