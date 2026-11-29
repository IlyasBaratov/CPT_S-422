package Del2;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import Del2.HalsteadVolumeCheck;

class HalsteadVolumeCheckTest {

    private DetailAST createToken(int type, String text) {
        DetailAST ast = mock(DetailAST.class);
        when(ast.getType()).thenReturn(type);
        when(ast.getText()).thenReturn(text);
        return ast;
    }

    @Test
    void testEmptyProgram() {
        HalsteadVolumeCheck check =
            new HalsteadVolumeCheck();

        assertEquals(0.0, check.getMetricValue());
    }

    @Test
    void testSingleDistinctToken() {
        HalsteadVolumeCheck check =
            new HalsteadVolumeCheck();

        check.visitToken(createToken(TokenTypes.IDENT, "x"));

        assertEquals(0.0, check.getMetricValue());
    }

    @Test
    void testMultipleDistinctTokens() {
        HalsteadVolumeCheck check =
            new HalsteadVolumeCheck();

        check.visitToken(createToken(TokenTypes.IDENT, "x"));
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.IDENT, "x"));
        check.visitToken(createToken(TokenTypes.ASSIGN, "="));

        assertEquals(6.33985, check.getMetricValue(), 0.00001);
    }

    @Test
    void testReset() {
        HalsteadVolumeCheck check =
            new HalsteadVolumeCheck();

        check.visitToken(createToken(TokenTypes.IDENT, "x"));
        check.visitToken(createToken(TokenTypes.PLUS, "+"));

        check.beginTree(mock(DetailAST.class));

        assertEquals(0.0, check.getMetricValue());
        assertEquals(0, check.getDistinctOperators());
        assertEquals(0, check.getDistinctOperands());
    }

    @Test
    void testGetMetricName() {
        HalsteadVolumeCheck check =
            new HalsteadVolumeCheck();

        assertEquals("Halstead Volume", check.getMetricName());
    }
}
