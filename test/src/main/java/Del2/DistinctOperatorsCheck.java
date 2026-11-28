package Del2;

/**
 * Counts the number of unique operators.
 */
public class DistinctOperatorsCheck extends HalsteadBaseCheck {

    @Override
    public String getMetricName() {
        return "Distinct Operators";
    }

    @Override
    public double getMetricValue() {
        return getDistinctOperators();
    }
}
