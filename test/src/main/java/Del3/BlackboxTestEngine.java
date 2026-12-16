package Del3;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AuditListener;

/** Runs real Java source files through all eight custom checks. */
public class BlackboxTestEngine {
    private static final String[] CHECKS = {
        "Del1.CommentCountCheck", "Del1.LoopCountCheck",
        "Del2.TotalOperatorsCheck", "Del2.TotalOperandsCheck",
        "Del2.DistinctOperatorsCheck", "Del2.DistinctOperandsCheck",
        "Del2.HalsteadLengthCheck", "Del2.HalsteadVolumeCheck"
    };

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args.length == 0 ? "src/test/resources/Del3" : args[0]);
        int batch = args.length > 1 ? Integer.parseInt(args[1]) : 2;
        run(folder, batch);
    }

    public static void run(Path folder, int maxBatch) throws Exception {
        Map<String, double[]> expected = new LinkedHashMap<>();
        List<File> inputs = new ArrayList<>();
        List<String> rows = Files.readAllLines(folder.resolve("cases.csv"));
        for (String line : rows.subList(1, rows.size())) {
            if (line.isBlank()) continue;
            String[] row = line.split(",");
            if (Integer.parseInt(row[1]) > maxBatch) continue;
            double[] values = new double[8];
            for (int i = 0; i < 6; i++) values[i] = Integer.parseInt(row[i + 3]);
            values[6] = values[2] + values[3];
            double vocabulary = values[4] + values[5];
            values[7] = vocabulary == 0 ? 0 : values[6] * Math.log(vocabulary) / Math.log(2);
            expected.put(row[0], values);
            File file = folder.resolve("fixtures").resolve(row[0]).toFile();
            if (!file.isFile()) throw new IllegalArgumentException("Missing fixture: " + file);
            inputs.add(file);
        }
        if (inputs.isEmpty()) throw new IllegalArgumentException("No selected cases");

        DefaultConfiguration root = new DefaultConfiguration("Checker");
        root.addProperty("localeLanguage", "en");
        root.addProperty("localeCountry", "US");
        DefaultConfiguration walker = new DefaultConfiguration("TreeWalker");
        root.addChild(walker);
        for (String check : CHECKS) walker.addChild(new DefaultConfiguration(check));

        Map<String, Map<String, Double>> actual = new LinkedHashMap<>();
        List<String> failures = new ArrayList<>();
        Checker checker = new Checker();
        try {
            checker.setModuleClassLoader(BlackboxTestEngine.class.getClassLoader());
            checker.configure(root);
            checker.addListener(new AuditListener() {
                public void auditStarted(AuditEvent event) {}
                public void auditFinished(AuditEvent event) {}
                public void fileStarted(AuditEvent event) {}
                public void fileFinished(AuditEvent event) {}

                public void addError(AuditEvent event) {
                    String file = new File(event.getFileName()).getName();
                    String source = event.getSourceName();
                    String message = event.getMessage();
                    System.out.println(file + " | " + source + " | " + message);
                    // Del1: "comment.count is 3 IB"; Del2: "Halstead Volume: 28.435".
                    String number = message.replaceFirst("^.*(?: is |: )", "")
                            .replace(" IB", "").replace(",", "").trim();
                    try {
                        double value = Double.parseDouble(number);
                        Map<String, Double> metrics = actual.computeIfAbsent(file,
                                key -> new LinkedHashMap<>());
                        if (metrics.put(source, value) != null)
                            failures.add(file + ": duplicate result for " + source);
                    } catch (NumberFormatException exception) {
                        failures.add(file + ": unrecognized audit message: " + message);
                    }
                }

                public void addException(AuditEvent event, Throwable error) {
                    failures.add(event.getFileName() + ": " + error);
                }
            });
            checker.process(inputs);
        } finally {
            checker.destroy();
        }

        int passed = 0;
        int examined = 0;
        for (Map.Entry<String, double[]> entry : expected.entrySet()) {
            String file = entry.getKey();
            Map<String, Double> observed = actual.getOrDefault(file, Map.of());
            if (observed.size() != CHECKS.length)
                failures.add(file + ": expected 8 distinct metric reports, received " + observed.size());
            for (int i = 0; i < CHECKS.length; i++) {
                double want = entry.getValue()[i];
                Double got = observed.get(CHECKS[i]);
                examined++;
                // MessageFormat rounds numeric outputs to three decimal places.
                boolean match = got != null && Math.abs(want - got) <= (i == 7 ? 0.00051 : 0);
                if (match) passed++;
                else failures.add(file + " / " + CHECKS[i] + ": expected " + want + ", actual " + got);
                System.out.printf(java.util.Locale.US, "%s %s %s expected=%.3f actual=%s%n",
                        match ? "PASS" : "FAIL", file, CHECKS[i], want, got);
            }
        }
        System.out.println("Black-box assertions: " + passed + "/" + examined + " passed");
        if (!failures.isEmpty()) throw new AssertionError(String.join(System.lineSeparator(), failures));
    }
}
