package Del2;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;

import Del2.HalsteadLengthCheck;

class HalsteadLengthCheckTest {

    private DetailAST createToken(int type, String text) {
        DetailAST ast = mock(DetailAST.class);
        when(ast.getType()).thenReturn(type);
        when(ast.getText()).thenReturn(text);
        return ast;
    }

    @Test
    void testEmptyProgram() {
        HalsteadLengthCheck check =
            new HalsteadLengthCheck();

        check.beginTree(mock(DetailAST.class));

        assertEquals(0.0, check.getMetricValue());
    }

    @Test
    void testOperatorsOnly() {
        HalsteadLengthCheck check =
            new HalsteadLengthCheck();

        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.MINUS, "-"));

        assertEquals(2.0, check.getMetricValue());
    }

    @Test
    void testOperandsOnly() {
        HalsteadLengthCheck check =
            new HalsteadLengthCheck();

        check.visitToken(createToken(TokenTypes.IDENT, "x"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        assertEquals(2.0, check.getMetricValue());
    }

    @Test
    void testOperatorsAndOperands() {
        HalsteadLengthCheck check =
            new HalsteadLengthCheck();

        check.visitToken(createToken(TokenTypes.IDENT, "x"));
        check.visitToken(createToken(TokenTypes.ASSIGN, "="));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        assertEquals(3.0, check.getMetricValue());
    }

    @Test
    void testRepeatedOperands() {
        HalsteadLengthCheck check =
            new HalsteadLengthCheck();

        check.visitToken(createToken(TokenTypes.IDENT, "x"));
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.IDENT, "x"));

        assertEquals(3.0, check.getMetricValue());
    }

    @Test
    void testIgnoredToken() {
        HalsteadLengthCheck check =
            new HalsteadLengthCheck();

        check.visitToken(createToken(TokenTypes.SEMI, ";"));

        assertEquals(0.0, check.getMetricValue());
    }

    @Test
    void testGetMetricName() {
        HalsteadLengthCheck check =
            new HalsteadLengthCheck();

        assertEquals("Halstead Length", check.getMetricName());
    }
    
    @Test
    void testFinishTree() throws Exception {
        HalsteadLengthCheck check = new HalsteadLengthCheck();

        check.configure(
            new DefaultConfiguration("HalsteadLengthCheck")
        );

        DetailAST ast = mock(DetailAST.class);
        when(ast.getLineNo()).thenReturn(1);

        check.beginTree(ast);
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.finishTree(ast);

        assertEquals(1.0, check.getMetricValue());
        assertEquals(1, check.getViolations().size());
    }

    @Test
    void testFinishTreeWithNullRoot() throws Exception {
        HalsteadLengthCheck check = new HalsteadLengthCheck();

        check.configure(
            new DefaultConfiguration("HalsteadLengthCheck")
        );

        check.beginTree(null);
        check.finishTree(null);

        assertEquals(0.0, check.getMetricValue());
        assertEquals(1, check.getViolations().size());
    }

}
