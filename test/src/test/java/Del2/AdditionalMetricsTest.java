package Del2;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class AdditionalMetricsTest {

    private DetailAST token(int type, String text) {

        DetailAST ast = mock(DetailAST.class);

        when(ast.getType()).thenReturn(type);
        when(ast.getText()).thenReturn(text);

        return ast;
    }

    private void addTokens(HalsteadBaseCheck check) {

        check.beginTree(null);

        check.visitToken(token(TokenTypes.IDENT, "x"));
        check.visitToken(token(TokenTypes.ASSIGN, "="));
        check.visitToken(token(TokenTypes.IDENT, "x"));
        check.visitToken(token(TokenTypes.PLUS, "+"));
        check.visitToken(token(TokenTypes.IDENT, "y"));
        check.visitToken(token(TokenTypes.PLUS, "+"));
        check.visitToken(token(TokenTypes.NUM_INT, "2"));

        // This punctuation should be ignored.
        check.visitToken(token(TokenTypes.SEMI, ";"));
    }

    @Test
    void testTotalOperators() {

        TotalOperatorsCheck check =
                new TotalOperatorsCheck();

        addTokens(check);

        assertEquals(3.0, check.getMetricValue());
        assertEquals("Total Operators", check.getMetricName());
    }

    @Test
    void testTotalOperands() {

        TotalOperandsCheck check =
                new TotalOperandsCheck();

        addTokens(check);

        assertEquals(4.0, check.getMetricValue());
        assertEquals("Total Operands", check.getMetricName());
    }

    @Test
    void testDistinctOperators() {

        DistinctOperatorsCheck check =
                new DistinctOperatorsCheck();

        addTokens(check);

        assertEquals(2.0, check.getMetricValue());
        assertEquals("Distinct Operators",
                check.getMetricName());
    }

    @Test
    void testDistinctOperands() {

        DistinctOperandsCheck check =
                new DistinctOperandsCheck();

        addTokens(check);

        assertEquals(3.0, check.getMetricValue());
        assertEquals("Distinct Operands",
                check.getMetricName());
    }

    @Test
    void testResetAllMetrics() {

        HalsteadLengthCheck check =
                new HalsteadLengthCheck();

        addTokens(check);

        assertEquals(7.0, check.getMetricValue());

        check.beginTree(null);

        assertEquals(0, check.getTotalOperators());
        assertEquals(0, check.getTotalOperands());
        assertEquals(0, check.getDistinctOperators());
        assertEquals(0, check.getDistinctOperands());
    }

    @Test
    void testAcceptableAndRequiredTokens() {

        HalsteadLengthCheck check =
                new HalsteadLengthCheck();

        assertArrayEquals(
                check.getDefaultTokens(),
                check.getAcceptableTokens());

        assertArrayEquals(
                check.getDefaultTokens(),
                check.getRequiredTokens());
    }

    @Test
    void testUnaryOperator() {

        TotalOperatorsCheck check =
                new TotalOperatorsCheck();

        check.visitToken(token(TokenTypes.UNARY_MINUS, "-"));
        check.visitToken(token(TokenTypes.NUM_INT, "2"));

        assertEquals(1.0, check.getMetricValue());
        assertEquals(1, check.getTotalOperands());
    }
}