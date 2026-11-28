package Del2;

public class HalsteadVolumeCheck extends HalsteadBaseCheck {

    @Override
    public String getMetricName() {
        return "Halstead Volume";
    }

    @Override
    public double getMetricValue() {

        int length =
            getTotalOperators() + getTotalOperands();

        int vocabulary =
            getDistinctOperators() + getDistinctOperands();

        if (vocabulary == 0) {
            return 0;
        }

        return length *
            (Math.log(vocabulary) / Math.log(2));
    }
}
