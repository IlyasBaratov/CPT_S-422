package Del1;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;

import Del1.CommentCountCheck;

class CommentCountCheckTest {

    @Test
    void testBeginTree() {
        CommentCountCheck check = new CommentCountCheck();
        check.beginTree(mock(DetailAST.class));

        assertEquals(0, check.getCommentCount());
    }

    @Test
    void testVisitToken() {
        CommentCountCheck check = new CommentCountCheck();
        DetailAST ast = mock(DetailAST.class);

        check.beginTree(ast);
        check.visitToken(ast);

        assertEquals(1, check.getCommentCount());
    }

    @Test
    void testMultipleComments() {
        CommentCountCheck check = new CommentCountCheck();
        DetailAST ast = mock(DetailAST.class);

        check.beginTree(ast);
        check.visitToken(ast);
        check.visitToken(ast);
        check.visitToken(ast);

        assertEquals(3, check.getCommentCount());
    }

    @Test
    void testResetCount() {
        CommentCountCheck check = new CommentCountCheck();
        DetailAST ast = mock(DetailAST.class);

        check.beginTree(ast);
        check.visitToken(ast);
        check.beginTree(ast);

        assertEquals(0, check.getCommentCount());
    }

    @Test
    void testGetDefaultTokens() {
        CommentCountCheck check = new CommentCountCheck();

        assertArrayEquals(new int[] {
            TokenTypes.SINGLE_LINE_COMMENT,
            TokenTypes.BLOCK_COMMENT_BEGIN
        }, check.getDefaultTokens());
    }

    @Test
    void testGetAcceptableTokens() {
        CommentCountCheck check = new CommentCountCheck();

        assertArrayEquals(
            check.getDefaultTokens(),
            check.getAcceptableTokens()
        );
    }

    @Test
    void testGetRequiredTokens() {
        CommentCountCheck check = new CommentCountCheck();

        assertEquals(0, check.getRequiredTokens().length);
    }

    @Test
    void testIsCommentNodesRequired() {
        CommentCountCheck check = new CommentCountCheck();

        assertTrue(check.isCommentNodesRequired());
    }
    
    @Test
    void testFinishTree() throws Exception {
        CommentCountCheck check = new CommentCountCheck();

        check.configure(
            new DefaultConfiguration("CommentCountCheck")
        );

        DetailAST ast = mock(DetailAST.class);
        when(ast.getLineNo()).thenReturn(1);

        check.beginTree(ast);
        check.visitToken(ast);
        check.finishTree(ast);

        assertEquals(1, check.getCommentCount());
        assertEquals(1, check.getViolations().size());
    }

}
