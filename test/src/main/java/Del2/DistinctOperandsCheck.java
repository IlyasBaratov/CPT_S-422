package Del2;

/**
 * Counts the number of unique operands.
 */
public class DistinctOperandsCheck extends HalsteadBaseCheck {

    @Override
    public String getMetricName() {
        return "Distinct Operands";
    }

    @Override
    public double getMetricValue() {
        return getDistinctOperands();
    }
}
