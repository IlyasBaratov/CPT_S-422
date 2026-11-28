package Del2;

/**
 * Counts the total number of operand occurrences.
 */
public class TotalOperandsCheck extends HalsteadBaseCheck {

    @Override
    public String getMetricName() {
        return "Total Operands";
    }

    @Override
    public double getMetricValue() {
        return getTotalOperands();
    }
}
