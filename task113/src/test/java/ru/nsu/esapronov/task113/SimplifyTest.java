package ru.nsu.esapronov.task113;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Проверки правил упрощения и сохранения исходного дерева. */
class SimplifyTest {
    @Test
    void foldsConstantExpressionsAndSubexpressions() {
        assertEquals("9", Expression.parse("(2 + 3) * 2 - 7 / 4").simplify().toString());
        assertEquals("(x+6)", Expression.parse("x + 2 * 3").simplify().toString());
        assertEquals("-2", Expression.parse("-7 / 3").simplify().toString());
        assertThrows(ArithmeticException.class, () -> Expression.parse("1 / 0").simplify());
    }

    @Test
    void simplifiesMultiplicationOnEitherSide() {
        for (String text : new String[]{"0*x", "x*0", "(2-2)*(x+y)", "x*(y-y)"}) {
            assertEquals("0", Expression.parse(text).simplify().toString(), text);
        }
        for (String text : new String[]{"1*x", "x*1", "(3-2)*x", "x*(4/4)"}) {
            assertEquals("x", Expression.parse(text).simplify().toString(), text);
        }
    }

    @Test
    void subtractsStructurallyIdenticalExpressions() {
        for (String text : new String[]{"x-x", "(x+y)*(z-2)-(x+y)*(z-2)",
            "x*1-x", "(x+2*3)-(x+6)"}) {
            assertEquals("0", Expression.parse(text).simplify().toString(), text);
        }
        assertEquals("((x+y)-(y+x))",
                Expression.parse("(x+y)-(y+x)").simplify().toString());
        assertEquals("((x+y)-(x-y))",
                Expression.parse("(x+y)-(x-y)").simplify().toString());
    }

    @Test
    void cascadesSimplifications() {
        assertEquals("0", Expression.parse("(x-x)*y+2*(3-3)").simplify().toString());
        assertEquals("y", Expression.parse("(x-x+1)*(y*1)").simplify().toString());
    }

    @Test
    void createsANewTreeAndPreservesOriginal() {
        Expression original = Expression.parse("(x*1)+(2*3)");
        Expression simplified = original.simplify();
        assertNotSame(original, simplified);
        assertNotSame(((BinaryExpression) original).left,
                ((BinaryExpression) simplified).left);
        assertEquals("((x*1)+(2*3))", original.toString());
        assertEquals("(x+6)", simplified.toString());
        assertEquals(original.eval("x=7"), simplified.eval("x=7"));
        assertEquals(simplified, simplified.simplify());
        assertNotSame(original, original.simplify());
    }

    @Test
    void copiesLeavesAndUnchangedOperations() {
        for (String text : new String[]{"x", "42", "x+y", "x-y", "x*y", "x/y"}) {
            Expression original = Expression.parse(text);
            Expression simplified = original.simplify();
            assertNotSame(original, simplified);
            assertEquals(original, simplified);
            assertEquals(original.hashCode(), simplified.hashCode());
        }
    }
}
