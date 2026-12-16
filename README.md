# CPT S 422 Checkstyle Metrics

The Maven project is in [test/](test/). It contains two custom Checkstyle checks for Deliverable 1 and six Halstead checks for Deliverable 2.

| Check | Definition |
|---|---|
| CommentCountCheck | Count each line, block or Javadoc comment once. |
| LoopCountCheck | Count each for, enhanced for, while and do-while statement once. |
| TotalOperatorsCheck / TotalOperandsCheck | Count occurrences of supported operator/operand tokens. |
| DistinctOperatorsCheck / DistinctOperandsCheck | Count unique operator kinds or operand texts. |
| HalsteadLengthCheck | Sum total operator and operand counts. |
| HalsteadVolumeCheck | Length times log2 of vocabulary, with zero for empty vocabulary. |

[Deliverable 3 report, fault models, results and instructions](Del3/README.md).

From the repository root, enter `test/` and use Java 21 (JDK) and Maven:
```sh
cd test
mvn clean test
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```
