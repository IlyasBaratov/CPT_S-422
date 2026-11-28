package Del2;

import java.util.HashSet;
import java.util.Set;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public abstract class HalsteadBaseCheck extends AbstractCheck {

    private int totalOperators;
    private int totalOperands;

    private final Set<Integer> operators = new HashSet<>();
    private final Set<String> operands = new HashSet<>();

    private static final int[] OPERATORS = {
        TokenTypes.ASSIGN,
        TokenTypes.PLUS,
        TokenTypes.MINUS,
        TokenTypes.STAR,
        TokenTypes.DIV,
        TokenTypes.MOD,
        TokenTypes.INC,
        TokenTypes.DEC,
        TokenTypes.POST_INC,
        TokenTypes.POST_DEC,
        TokenTypes.UNARY_PLUS,
        TokenTypes.UNARY_MINUS,
        TokenTypes.PLUS_ASSIGN,
        TokenTypes.MINUS_ASSIGN,
        TokenTypes.STAR_ASSIGN,
        TokenTypes.DIV_ASSIGN,
        TokenTypes.MOD_ASSIGN,
        TokenTypes.EQUAL,
        TokenTypes.NOT_EQUAL,
        TokenTypes.LT,
        TokenTypes.GT,
        TokenTypes.LE,
        TokenTypes.GE,
        TokenTypes.LAND,
        TokenTypes.LOR,
        TokenTypes.LNOT,
        TokenTypes.BAND,
        TokenTypes.BOR,
        TokenTypes.BXOR,
        TokenTypes.BNOT,
        TokenTypes.SL,
        TokenTypes.SR,
        TokenTypes.BSR,
        TokenTypes.SL_ASSIGN,
        TokenTypes.SR_ASSIGN,
        TokenTypes.BSR_ASSIGN,
        TokenTypes.BAND_ASSIGN,
        TokenTypes.BOR_ASSIGN,
        TokenTypes.BXOR_ASSIGN,
        TokenTypes.QUESTION,
        TokenTypes.LITERAL_INSTANCEOF
    };

    private static final int[] OPERANDS = {
        TokenTypes.IDENT,
        TokenTypes.NUM_INT,
        TokenTypes.NUM_FLOAT,
        TokenTypes.NUM_DOUBLE,
        TokenTypes.NUM_LONG,
        TokenTypes.STRING_LITERAL,
        TokenTypes.CHAR_LITERAL,
        TokenTypes.LITERAL_TRUE,
        TokenTypes.LITERAL_FALSE,
        TokenTypes.LITERAL_NULL
    };

    @Override
    public int[] getDefaultTokens() {
        int[] tokens =
            new int[OPERATORS.length + OPERANDS.length];

        System.arraycopy(OPERATORS, 0, tokens,
                         0, OPERATORS.length);

        System.arraycopy(OPERANDS, 0, tokens,
                         OPERATORS.length, OPERANDS.length);

        return tokens;
    }

    @Override
    public int[] getAcceptableTokens() {
        return getDefaultTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return getDefaultTokens();
    }

    @Override
    public void beginTree(DetailAST rootAST) {
        totalOperators = 0;
        totalOperands = 0;
        operators.clear();
        operands.clear();
    }

    @Override
    public void visitToken(DetailAST ast) {
        int type = ast.getType();

        if (contains(OPERATORS, type)) {
            totalOperators++;
            operators.add(type);
        } else if (contains(OPERANDS, type)) {
            totalOperands++;
            operands.add(ast.getText());
        }
    }

    private boolean contains(int[] tokens, int type) {
        for (int token : tokens) {
            if (token == type) {
                return true;
            }
        }
        return false;
    }

    public int getTotalOperators() {
        return totalOperators;
    }

    public int getTotalOperands() {
        return totalOperands;
    }

    public int getDistinctOperators() {
        return operators.size();
    }

    public int getDistinctOperands() {
        return operands.size();
    }

    @Override
    public void finishTree(DetailAST rootAST) {
        int line = rootAST == null ? 1 : rootAST.getLineNo();
        log(line, "metric.result", getMetricName(), getMetricValue());
    }

    public abstract String getMetricName();

    public abstract double getMetricValue();
}
