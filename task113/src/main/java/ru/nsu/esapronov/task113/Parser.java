package ru.nsu.esapronov.task113;

import static java.util.Objects.requireNonNull;

/** Разбор выражений с приоритетами операций и необязательными скобками. */
final class Parser {
    private final String text;
    private int position;

    /**
     * Создаёт разборщик для заданной строки.
     *
     * @param text строка с выражением
     */
    Parser(String text) {
        this.text = requireNonNull(text);
    }

    /**
     * Разбирает выражение и убеждается, что в строке не осталось лишних символов.
     *
     * @return дерево выражения
     */
    Expression parse() {
        Expression result = expression();

        skipSpaces();
        if (position != text.length()) {
            throw error("unexpected text");
        }

        return result;
    }

    /** Читает сумму или разность; операции выполняются слева направо. */
    private Expression expression() {
        Expression result = term();
        while (true) {
            if (take('+')) {
                result = new Add(result, term());
            } else if (take('-')) {
                result = new Sub(result, term());
            } else {
                return result;
            }
        }
    }

    /** Читает произведение или частное с более высоким приоритетом. */
    private Expression term() {
        Expression result = factor();
        while (true) {
            if (take('*')) {
                result = new Mul(result, factor());
            } else if (take('/')) {
                result = new Div(result, factor());
            } else {
                return result;
            }
        }
    }

    /** Читает число, переменную или выражение в группирующих скобках. */
    private Expression factor() {
        skipSpaces();
        if (take('(')) {
            Expression result = expression();
            if (!take(')')) {
                throw error("expected ')'");
            }
            return result;
        }

        int start = position;
        if (position < text.length() && text.charAt(position) == '-') {
            position++;
            if (position >= text.length() || !Character.isDigit(text.charAt(position))) {
                throw error("expected a number after '-'");
            }
        }

        if (position < text.length() && Character.isDigit(text.charAt(position))) {
            while (position < text.length() && Character.isDigit(text.charAt(position))) {
                position++;
            }
            try {
                return new Number(Integer.parseInt(
                        text.substring(start, position)));
            } catch (NumberFormatException ex) {
                throw error("integer is out of range");
            }
        }

        if (position < text.length()
                && (Character.isLetter(text.charAt(position)) || text.charAt(position) == '_')) {
            position++;
            while (position < text.length()
                    && (Character.isLetterOrDigit(text.charAt(position))
                    || text.charAt(position) == '_')) {
                position++;
            }
            return new Variable(text.substring(start, position));
        }

        throw error("expected a number, variable, or '('");
    }

    /**
     * Проверяет следующий символ и, если нашёл, переходит на него.
     *
     * @param expected ожидаемый символ
     * @return найден ли символ
     */
    private boolean take(char expected) {
        skipSpaces();

        if (position < text.length() && text.charAt(position) == expected) {
            position++;
            return true;
        }

        return false;
    }

    /**
     * Пропускает все пробелы до следующего символа.
     */
    private void skipSpaces() {
        while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
            position++;
        }
    }

    /**
     * Создаёт ошибку.
     *
     * @param message Текст ошибки.
     * @return Сама ошибка.
     */
    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " at position " + position);
    }
}
