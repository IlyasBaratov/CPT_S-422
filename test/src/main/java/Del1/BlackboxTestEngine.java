
package Del1;

import java.io.File;
import java.util.Collections;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AuditListener;

public class BlackboxTestEngine {

    public static void main(String[] args) throws Exception {

        File input = new File(args.length > 0 ? args[0]
                : "src/main/resources/CS422Halstead.java");

        if (!input.isFile()) {
            throw new IllegalArgumentException(
                    "File not found: " + input.getAbsolutePath());
        }

        DefaultConfiguration root =
                new DefaultConfiguration("Checker");

        DefaultConfiguration walker =
                new DefaultConfiguration("TreeWalker");

        root.addChild(walker);

        String[] checks = {
        		"Del1.LoopCountCheck",
        	    "Del1.CommentCountCheck",	
        	    "Del2.DistinctOperandsCheck",
        	    "Del2.DistinctOperatorsCheck",
        	    "Del2.TotalOperandsCheck",
        	    "Del2.TotalOperatorsCheck",
        	    "Del2.HalsteadLengthCheck",
        	    "Del2.HalsteadVolumeCheck"
        };

        for (String check : checks) {
            walker.addChild(new DefaultConfiguration(check));
        }

        Checker checker = new Checker();

        try {
            checker.setModuleClassLoader(
                    BlackboxTestEngine.class.getClassLoader());

            checker.configure(root);

            checker.addListener(new AuditListener() {

                @Override
                public void auditStarted(AuditEvent event) {
                    System.out.println("Blackbox test started.");
                }

                @Override
                public void auditFinished(AuditEvent event) {
                    System.out.println("Blackbox test finished.");
                }

                @Override
                public void fileStarted(AuditEvent event) {
                    System.out.println(
                            "Testing: " + event.getFileName());
                }

                @Override
                public void fileFinished(AuditEvent event) {
                }

                @Override
                public void addError(AuditEvent event) {
                    System.out.println(event.getSourceName()
                            + ": " + event.getMessage());
                }

                @Override
                public void addException(
                        AuditEvent event, Throwable error) {
                    error.printStackTrace();
                }
            });

            int errors = checker.process(
                    Collections.singletonList(input));

            System.out.println(
                    "Checkstyle error-severity reports: " + errors);

        } finally {
            checker.destroy();
        }
    }
}
