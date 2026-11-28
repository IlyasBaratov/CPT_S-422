package Del2;

/**
 * Counts the total number of operator occurrences.
 */
public class TotalOperatorsCheck extends HalsteadBaseCheck {

    @Override
    public String getMetricName() {
        return "Total Operators";
    }

    @Override
    public double getMetricValue() {
        return getTotalOperators();
    }
}
