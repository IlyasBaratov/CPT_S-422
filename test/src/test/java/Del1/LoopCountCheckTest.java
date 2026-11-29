package Del1;

import static org.junit.jupiter.api.Assertions.*;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import Del1.LoopCountCheck;

class LoopCountCheckTest {

    @Test
    void startsWithZeroLoops() {
        LoopCountCheck check = new LoopCountCheck();
        check.beginTree(mock(DetailAST.class));
        assertEquals(0, check.getLoopCount());
    }

    @Test
    void countsOneLoop() {
        LoopCountCheck check = new LoopCountCheck();
        check.beginTree(mock(DetailAST.class));
        check.visitToken(mock(DetailAST.class));
        assertEquals(1, check.getLoopCount());
    }

    @Test
    void countsThreeLoops() {
        LoopCountCheck check = new LoopCountCheck();
        check.beginTree(mock(DetailAST.class));
        check.visitToken(mock(DetailAST.class));
        check.visitToken(mock(DetailAST.class));
        check.visitToken(mock(DetailAST.class));
        assertEquals(3, check.getLoopCount());
    }

    @Test
    void resetsCountForNewFile() {
        LoopCountCheck check = new LoopCountCheck();
        check.beginTree(mock(DetailAST.class));
        check.visitToken(mock(DetailAST.class));
        check.visitToken(mock(DetailAST.class));
        check.beginTree(mock(DetailAST.class));
        assertEquals(0, check.getLoopCount());
    }

    @Test
    void checksForWhileAndDoLoops() {
        LoopCountCheck check = new LoopCountCheck();
        int[] expected = {
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO
        };
        assertArrayEquals(expected, check.getDefaultTokens());
    }

    @Test
    void acceptableTokensMatchDefaultTokens() {
        LoopCountCheck check = new LoopCountCheck();
        assertArrayEquals(check.getDefaultTokens(), check.getAcceptableTokens());
    }

    @Test
    void noRequiredTokens() {
        LoopCountCheck check = new LoopCountCheck();
        assertEquals(0, check.getRequiredTokens().length);
    }
    
    @Test
    void testFinishTree() throws Exception {
        LoopCountCheck check = new LoopCountCheck();

        check.configure(
            new DefaultConfiguration("LoopCountCheck")
        );

        DetailAST ast = mock(DetailAST.class);
        when(ast.getLineNo()).thenReturn(1);

        check.beginTree(ast);
        check.visitToken(ast);
        check.finishTree(ast);

        assertEquals(1, check.getLoopCount());
        assertEquals(1, check.getViolations().size());
    }

}
