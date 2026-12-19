# CPT S 422 — Checkstyle Metrics

**Deliverable 3 | Software Engineering Principles II | Washington State University Everett**

This Maven project implements custom Checkstyle checks and evaluates their correctness using white-box testing, black-box testing, coverage analysis, and mutation testing.

## Implemented metrics

The checks analyze Java source files through Checkstyle's abstract syntax tree (AST). They report one value per file.

| Check | Definition / implementation assumption |
|---|---|
| `CommentCountCheck` | Counts each single-line comment, block comment, and Javadoc comment once; counts comments, not comment lines. |
| `LoopCountCheck` | Counts each traditional or enhanced `for`, `while`, or `do-while` loop once, including nested loops. |
| `TotalOperatorsCheck` | Number of occurrences of recognized operator AST tokens (N1). |
| `TotalOperandsCheck` | Number of occurrences of recognized identifier and literal AST tokens (N2). |
| `DistinctOperatorsCheck` | Number of distinct recognized operator token types (n1). |
| `DistinctOperandsCheck` | Number of distinct recognized operand token texts (n2). |
| `HalsteadLengthCheck` | Program length: N = N1 + N2. |
| `HalsteadVolumeCheck` | Program volume: V = N × log2(n), where n = n1 + n2. Returns 0 for an empty vocabulary. |

### Metric assumptions and limitations

- `HalsteadBaseCheck` shares token recognition, counters, and distinct sets among the six Halstead checks. State resets for each source file.
- Recognized operators include assignment, arithmetic, unary, increment/decrement, compound assignment, comparison, logical, bitwise, shift, ternary, and `instanceof` AST tokens. General punctuation and most Java keywords are not counted as operators. This is a project-specific token-based definition, not a full semantic implementation of Halstead metrics.
- Operands include all identifier tokens (including class, method, variable and reference-type names), integer, floating-point, string and character literals, and boolean/null literals. Primitive type keywords are not counted as operands under this definition. The same identifier text in different scopes counts as one distinct operand. Values with different literal spellings may count separately.
- Operator uniqueness is based on AST token type, so unary and binary minus, or prefix and postfix increment, can be distinct; operators with repeated occurrences contribute to the total count each time.
- Structural delimiters such as parentheses, braces, brackets, and semicolons are excluded from the selected operator list. AST token reuse in non-expression contexts can make token-based counting imprecise.
- The checks are intended for parsable Java source. Invalid source, unusual language constructs, and all possible AST/token combinations are not exhaustively tested.
- The extra-credit method-reference and cyclomatic-complexity metrics are outside the scope of this deliverable.

## Project layout

```text
CPT_S-422/
├── README.md
├── Deliverable3_Report.md
├── evidence/ (supporting test outputs)
└── test/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/
        │   │   ├── Del1/  (comment and loop checks; console engine)
        │   │   └── Del2/  (Halstead checks and shared base)
        │   └── resources/ (metric message bundles)
        └── test/
            ├── java/
            │   ├── Del1/  (comment and loop unit tests)
            │   ├── Del2/  (Halstead unit tests)
            │   └── Del3/  (BlackBoxMetricTest.java)
            └── resources/
                └── blackbox/ (six Java source fixtures)
```

## Testing

- **White-box:** JUnit tests use Mockito to create AST nodes and exercise metric methods. `AdditionalMetricsTest` adds assertions for total/distinct counts, state resets, token configuration and unary operators. 
- **Black-box:** `BlackBoxMetricTest` passes Java source fixtures through a real Checkstyle Checker/TreeWalker, collects metric audit events and asserts expected results. Batch 1 covers elementary input; Batch 2 adds unary operators, nested and enhanced loops, multiline/Javadoc comments, comment-like text inside strings and file-to-file resets. The existing `BlackboxTestEngine` can display metric results at the console.
- **Mutation:** PIT makes small changes to the check implementations and runs the white-box tests against them. A killed mutant is one detected by a test. JaCoCo measures instruction, line and branch coverage.

## How to run

Requirements: JDK 21 and Maven; Eclipse is optional. Maven resolves Checkstyle, JUnit Jupiter, Mockito, JaCoCo and PIT through the project POM. The recorded runs used Surefire 3.5.4, JaCoCo 0.8.14 and PIT 1.18.2.

From the repository root, change to the Maven module:

```powershell
cd test
java -version
mvn -version
```

Run the white-box suite and generate JaCoCo coverage:

```powershell
mvn clean test "-Dtest=Del1.*Test,Del2.*Test"
```

Open `target/site/jacoco/index.html`. Run mutation analysis:

```powershell
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Open the PIT HTML report under `target/pit-reports/`. Run both black-box test batches:

```powershell
mvn test "-Dtest=BlackBoxMetricTest"
```

Run the assignment's unit and black-box tests together:

```powershell
mvn test "-Dtest=Del1.*Test,Del2.*Test,Del3.*Test"
```

Copy reports outside `target/` before using `mvn clean`. For a white-box-only coverage comparison, run the clean, filtered white-box command before the black-box command; later tests can add to JaCoCo execution data.

## Results

| Measure | Initial | Improved |
|---|---:|---:|
| PIT target line coverage | 65/83 (78%) | 83/83 (100%) |
| Mutation coverage | 38/52 (73%) | 49/52 (94%) |
| Del2 instruction coverage (JaCoCo) | 85% | 100% |
| Del2 branch coverage (JaCoCo) | 100% | 100% |
| Black-box batch methods passing | 1/1 | 2/2 |

The improved white-box run passed 38 tests (no failures, errors, or skips). The final black-box run passed both batch methods. Three PIT mutants still survived, and zero mutants lacked coverage. See the report for complete results, assumptions, fault models, discussion, and limitations. No claim is made that every possible Java input or fault is covered.
