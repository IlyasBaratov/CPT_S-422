package Del3;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AuditListener;

class BlackBoxMetricTest {

    private static final String[] CHECKS = {
        "Del1.CommentCountCheck",
        "Del1.LoopCountCheck",
        "Del2.TotalOperatorsCheck",
        "Del2.TotalOperandsCheck",
        "Del2.DistinctOperatorsCheck",
        "Del2.DistinctOperandsCheck",
        "Del2.HalsteadLengthCheck",
        "Del2.HalsteadVolumeCheck"
    };

    private Map<String, Map<String, String>> runChecks(
            String... filenames) throws Exception {

        Map<String, Map<String, String>> results =
                new HashMap<>();

        DefaultConfiguration root =
                new DefaultConfiguration("Checker");

        DefaultConfiguration walker =
                new DefaultConfiguration("TreeWalker");

        root.addChild(walker);

        for (String check : CHECKS) {
            walker.addChild(new DefaultConfiguration(check));
        }

        List<File> files = java.util.Arrays.stream(filenames)
                .map(name -> new File(
                        "src/test/resources/blackbox", name))
                .toList();

        for (File file : files) {
            assertTrue(file.isFile(),
                    "Missing input: " + file.getAbsolutePath());
        }

        Checker checker = new Checker();

        try {
            checker.setModuleClassLoader(
                    getClass().getClassLoader());

            checker.configure(root);

            checker.addListener(new AuditListener() {

                @Override
                public void auditStarted(AuditEvent event) {}

                @Override
                public void auditFinished(AuditEvent event) {}

                @Override
                public void fileStarted(AuditEvent event) {}

                @Override
                public void fileFinished(AuditEvent event) {}

                @Override
                public void addError(AuditEvent event) {

                    String filename =
                            new File(event.getFileName())
                                    .getName();

                    Map<String, String> metrics =
                            results.computeIfAbsent(
                                    filename,
                                    key -> new HashMap<>());

                    assertNull(metrics.put(
                            event.getSourceName(),
                            event.getMessage()),
                            "Duplicate metric result");
                }

                @Override
                public void addException(
                        AuditEvent event, Throwable error) {

                    fail("Checkstyle execution failed", error);
                }
            });

            checker.process(files);

        } finally {
            checker.destroy();
        }

        return results;
    }

    private void assertValue(
            Map<String, String> metrics,
            String check,
            double expected) {

        String message = metrics.get(check);

        assertNotNull(message,
                "Missing result for " + check);

        String number = message.contains(" is ")
                ? message.substring(
                        message.lastIndexOf(" is ") + 4)
                : message.substring(
                        message.lastIndexOf(":") + 1);

        number = number
                .replace("IB", "")
                .replace(",", "")
                .trim();

        double actual = Double.parseDouble(number);

        assertEquals(expected, actual, 0.001, check);
    }

    private void assertMetrics(
            Map<String, String> metrics,
            int comments,
            int loops,
            int totalOperators,
            int totalOperands,
            int distinctOperators,
            int distinctOperands) {

        assertNotNull(metrics);
        assertEquals(8, metrics.size());

        int length = totalOperators + totalOperands;
        int vocabulary = distinctOperators + distinctOperands;

        double volume = vocabulary == 0 ? 0 :
                length * Math.log(vocabulary) / Math.log(2);

        assertValue(metrics,
                "Del1.CommentCountCheck", comments);

        assertValue(metrics,
                "Del1.LoopCountCheck", loops);

        assertValue(metrics,
                "Del2.TotalOperatorsCheck", totalOperators);

        assertValue(metrics,
                "Del2.TotalOperandsCheck", totalOperands);

        assertValue(metrics,
                "Del2.DistinctOperatorsCheck", distinctOperators);

        assertValue(metrics,
                "Del2.DistinctOperandsCheck", distinctOperands);

        assertValue(metrics,
                "Del2.HalsteadLengthCheck", length);

        assertValue(metrics,
                "Del2.HalsteadVolumeCheck", volume);
    }

    @Test
    void batch1BasicMetrics() throws Exception {

        var results = runChecks(
                "Empty.java",
                "Arithmetic.java",
                "Basic.java");

        assertMetrics(results.get("Empty.java"),
                0, 0, 0, 1, 0, 1);

        assertMetrics(results.get("Arithmetic.java"),
                0, 0, 2, 4, 2, 3);

        assertMetrics(results.get("Basic.java"),
                1, 1, 0, 2, 0, 2);
    }
    @Test
    void batch2AdvancedMetrics() throws Exception {

        var results = runChecks(
                "Unary.java",
                "Mixed.java",
                "Text.java",
                "Empty.java");

        assertMetrics(results.get("Unary.java"),
                0, 0, 5, 7, 3, 5);

        assertMetrics(results.get("Mixed.java"),
                3, 3, 0, 7, 0, 6);

        assertMetrics(results.get("Text.java"),
                1, 0, 1, 4, 1, 4);

        assertMetrics(results.get("Empty.java"),
                0, 0, 0, 1, 0, 1);
    }
}