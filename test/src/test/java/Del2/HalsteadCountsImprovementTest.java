package Del2;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class HalsteadCountsImprovementTest {
    private DetailAST token(int type, String text) {
        DetailAST ast = mock(DetailAST.class);
        when(ast.getType()).thenReturn(type);
        when(ast.getText()).thenReturn(text);
        return ast;
    }

    @Test
    void individualMetricsDistinguishTotalsAndUniqueTokens() {
        HalsteadBaseCheck[] checks = { new TotalOperatorsCheck(), new TotalOperandsCheck(),
            new DistinctOperatorsCheck(), new DistinctOperandsCheck() };
        String[] names = { "Total Operators", "Total Operands", "Distinct Operators", "Distinct Operands" };
        double[] expected = { 3, 4, 2, 3 };
        for (int i = 0; i < checks.length; i++) {
            HalsteadBaseCheck check = checks[i];
            check.beginTree(null);
            check.visitToken(token(TokenTypes.PLUS, "+"));
            check.visitToken(token(TokenTypes.PLUS, "+"));
            check.visitToken(token(TokenTypes.MINUS, "-"));
            check.visitToken(token(TokenTypes.IDENT, "x"));
            check.visitToken(token(TokenTypes.IDENT, "x"));
            check.visitToken(token(TokenTypes.IDENT, "y"));
            check.visitToken(token(TokenTypes.NUM_INT, "1"));
            check.visitToken(token(TokenTypes.SEMI, ";"));
            assertEquals(names[i], check.getMetricName());
            assertEquals(expected[i], check.getMetricValue());
            check.beginTree(null);
            assertEquals(0.0, check.getMetricValue());
        }
    }

    @Test
    void registeredTokensIncludeBoundaryCasesAndExcludePunctuation() {
        HalsteadBaseCheck check = new HalsteadLengthCheck();
        int[] tokens = check.getDefaultTokens();
        assertArrayEquals(tokens, check.getAcceptableTokens());
        assertArrayEquals(tokens, check.getRequiredTokens());
        assertTrue(java.util.Arrays.stream(tokens).anyMatch(t -> t == TokenTypes.ASSIGN));
        assertTrue(java.util.Arrays.stream(tokens).anyMatch(t -> t == TokenTypes.LITERAL_INSTANCEOF));
        assertTrue(java.util.Arrays.stream(tokens).anyMatch(t -> t == TokenTypes.LITERAL_NULL));
        assertFalse(java.util.Arrays.stream(tokens).anyMatch(t -> t == TokenTypes.SEMI));
        assertEquals(tokens.length, java.util.Arrays.stream(tokens).distinct().count());
    }

    @Test
    void volumeUsesLengthAndDistinctVocabulary() {
        HalsteadVolumeCheck check = new HalsteadVolumeCheck();
        check.visitToken(token(TokenTypes.ASSIGN, "="));
        check.visitToken(token(TokenTypes.IDENT, "x"));
        check.visitToken(token(TokenTypes.IDENT, "x"));
        check.visitToken(token(TokenTypes.NUM_INT, "2"));
        assertEquals(4 * Math.log(3) / Math.log(2), check.getMetricValue(), 1e-10);
        check.beginTree(null);
        assertEquals(0.0, check.getMetricValue());
    }
}
