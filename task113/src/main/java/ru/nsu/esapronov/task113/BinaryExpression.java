package ru.nsu.esapronov.task113;

/** Общая основа операций с левым и правым операндами. */
abstract class BinaryExpression extends Expression {
    protected final Expression left;
    protected final Expression right;

    /**
     * Сохраняет операнды бинарной операции.
     *
     * @param left левый операнд
     * @param right правый операнд
     * @throws NullPointerException если операнд равен null
     */
    protected BinaryExpression(Expression left, Expression right) {
        this.left = java.util.Objects.requireNonNull(left);
        this.right = java.util.Objects.requireNonNull(right);
    }

    /**
     * Возвращает знак операции для строкового представления.
     *
     * @return символ операции
     */
    protected abstract char operator();

    /** Создаёт такую же операцию с новыми операндами. */
    protected abstract BinaryExpression withOperands(Expression left, Expression right);

    @Override
    public final Expression simplify() {
        Expression simpleLeft = left.simplify();
        Expression simpleRight = right.simplify();
        if (operator() == '*') {
            if (simpleLeft.equals(new Number(0)) || simpleRight.equals(new Number(0))) {
                return new Number(0);
            }
            if (simpleLeft.equals(new Number(1))) {
                return simpleRight;
            }
            if (simpleRight.equals(new Number(1))) {
                return simpleLeft;
            }
        }
        if (operator() == '-' && simpleLeft.equals(simpleRight)) {
            return new Number(0);
        }
        BinaryExpression result = withOperands(simpleLeft, simpleRight);
        if (simpleLeft instanceof Number && simpleRight instanceof Number) {
            return new Number(result.eval(java.util.Map.of()));
        }
        return result;
    }

    @Override
    public final boolean equals(Object other) {
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        BinaryExpression expression = (BinaryExpression) other;
        return left.equals(expression.left) && right.equals(expression.right);
    }

    @Override
    public final int hashCode() {
        return java.util.Objects.hash(getClass(), left, right);
    }

    /**
     * Записывает бинарную операцию вместе со скобками.
     *
     * @return строка вида (left+right)
     */
    @Override
    public final String toString() {
        return "(" + left + operator() + right + ")";
    }
}
