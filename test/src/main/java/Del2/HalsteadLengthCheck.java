package Del2;

public class HalsteadLengthCheck extends HalsteadBaseCheck {

    @Override
    public String getMetricName() {
        return "Halstead Length";
    }

    @Override
    public double getMetricValue() {
        return getTotalOperators() + getTotalOperands();
    }
}
