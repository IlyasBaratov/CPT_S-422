# Deliverable 3 — CPT S 422

## 1. Metric definitions and assumptions

The Maven project is in `test/`. Del1 counts comments and loops; Del2 contains six Halstead metrics sharing HalsteadBaseCheck. The original Del1 engine prints results for one input. The new Del3 engine compares Checkstyle audit messages with independently hand-counted expected values and reports pass/fail.

- Comments: count each line, block or Javadoc comment once, regardless of length. Comment markers in string literals are not comments.
- Loops: count each syntactic for (including enhanced for), while and do-while once. Nested loops count independently, not by iteration count.
- Halstead: count each identifier (including class and method names, reference type names) and supported literal occurrence as an operand. Distinct operands use token text, not variable identity. Numeric literals with different spellings are distinct. Operators are arithmetic, assignment, relational, logical, bitwise, shift, increment/decrement, unary sign, ternary question mark and instanceof tokens. Distinct operators use token kinds, so unary/binary minus and prefix/postfix increment are distinct. Parentheses, braces, brackets, separators, primitive types, calls themselves and control keywords are excluded. This is a project-specific lexical approximation, not full semantic Halstead analysis.
- N1 = total operators; N2 = total operands; n1 = distinct operators; n2 = distinct operands. Length N = N1 + N2; vocabulary n = n1 + n2; volume V = N × log2(n), with V = 0 when n = 0.
- Optional internal/external method references and cyclomatic complexity were not implemented.

## 2. Fault models (defined before fixtures)

| ID | Metric(s) | Potential fault |
|---|---|---|
| C1 | Comments | Miss block or Javadoc comments, or count each line of a block. |
| L1 | Loops | Omit for, while or do-while, or count the trailing while of do-while twice. |
| H1 | Total/distinct operators and operands; length/volume | Treat repeated tokens as unique occurrences or use totals instead of distinct counts. |
| H2 | Operators/operands; length/volume | Treat unary minus as part of a number or omit binary addition. |
| H3 | Operators/operands; length/volume | Count paired punctuation, braces or brackets as operators. |
| H4 | Operands; length/volume | Miss boolean, character, string or null literals; omit reference-type identifiers. |
| C2 | Comments/loops | Interpret comment-like text inside a string as a comment, or loop text inside a comment/string as a loop. |
| L2 | Loops | Miss enhanced for or nested loops. |
| H5 | Operators; length/volume | Collapse prefix and postfix increment into one operator kind. |
| H6 | Volume | Use the wrong logarithm or fail to handle a vocabulary of one. |
| R1 | All eight | Retain counts or distinct sets between input files. |

## 3. Black-box test design

First batch isolates basic features. Second batch adds cases the first batch did not distinguish (lexical traps, nesting, prefix/postfix, single-token vocabulary and state reset). The expected values are handwritten from the definitions, not obtained by calling the checks. Every case runs all eight checks. The same Checker instance processes all files in manifest order, so the final low-count case also checks reset.


| File | Batch | Fault(s) | Comments | Loops | N1 | N2 | n1 | n2 | Length | Volume (3 decimals) |
|---|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Comments.java | 1 | C1 | 3 | 0 | 0 | 1 | 0 | 1 | 1 | 0.000 |
| Loops.java | 1 | L1 | 0 | 3 | 0 | 4 | 0 | 4 | 4 | 8.000 |
| Repeated.java | 1 | H1 | 0 | 0 | 4 | 7 | 2 | 4 | 11 | 28.435 |
| Unary.java | 1 | H2 | 0 | 0 | 3 | 4 | 3 | 4 | 7 | 19.651 |
| Pairing.java | 1 | H3 | 0 | 0 | 1 | 4 | 1 | 4 | 5 | 11.610 |
| Literals.java | 1 | H4 | 0 | 0 | 4 | 11 | 1 | 11 | 15 | 53.774 |
| CommentLookalikes.java | 2 | C2 | 1 | 0 | 1 | 4 | 1 | 4 | 5 | 11.610 |
| Nested.java | 2 | L2 | 0 | 2 | 0 | 6 | 0 | 5 | 6 | 13.932 |
| Increment.java | 2 | H5 | 0 | 0 | 3 | 6 | 3 | 4 | 9 | 25.266 |
| Reset.java | 2 | H6/R1 | 0 | 0 | 0 | 1 | 0 | 1 | 1 | 0.000 |

### Black-box results

| Suite | Files | Passed metric assertions |
|---|---:|---:|
| Initial batch | 6 | 48/48 |
| Initial + improved batch | 10 | 80/80 |

The checks were compiled with Eclipse ECJ 3.41.0 and run with Java 21 and Checkstyle 14.1.0. The logs are in this folder. Checkstyle prints eight error-severity informational metric events per file; those are not eight failed assertions.

To verify that the second batch actually distinguishes a fault missed by the first, a temporary copy of HalsteadBaseCheck was changed to merge postfix increment with prefix increment in its distinct-operator set (`operators.add(type == TokenTypes.POST_INC ? TokenTypes.INC : type)`). The first batch still passed 48/48. The improved batch failed 2 assertions (distinct operators 2 instead of 3, volume 23.265 instead of 25.266) on Increment.java. The temporary fault was not left in the implementation. See blackbox-fault-experiment.txt.

## 4. White-box test improvement

Existing tests mock DetailAST and exercise the check lifecycle, counters, token registration, length and volume. The added HalsteadCountsImprovementTest verifies all four count wrapper classes, repeated and distinct tokens, ignored punctuation, token registration, reset and volume using a non-power-of-two vocabulary. PIT is restricted to the Del1/Del2 check classes and their white-box tests; the Del3 file-based tests are evaluated separately.


### White-box coverage results

Same check classes, Java 21 bytecode compiled with ECJ, JaCoCo 0.8.14. Only Del1 and Del2 white-box tests were selected (not Quiz2 or Del3). JaCoCo reports executable source-line and instruction coverage as proxies for statement coverage; it does not count Java statements directly.

| Measurement | Original tests | Improved tests | Change |
|---|---:|---:|---:|
| White-box tests passed | 31/31 | 34/34 | +3 tests |
| Line coverage | 122/143 (85.31%) | 143/143 (100%) | +14.69 pp |
| Instruction coverage | 475/541 (87.80%) | 541/541 (100%) | +12.20 pp |
| Branch coverage | 12/12 (100%) | 12/12 (100%) | 0 pp |

| Class | Lines before → after | Branches before → after |
|---|---|---|
| CommentCountCheck | 14/14 → 14/14 | N/A → N/A |
| DistinctOperandsCheck | 0/3 → 3/3 | N/A → N/A |
| DistinctOperatorsCheck | 0/3 → 3/3 | N/A → N/A |
| HalsteadBaseCheck | 81/90 → 90/90 | 10/10 → 10/10 |
| HalsteadLengthCheck | 3/3 → 3/3 | N/A → N/A |
| HalsteadVolumeCheck | 10/10 → 10/10 | 2/2 → 2/2 |
| LoopCountCheck | 14/14 → 14/14 | N/A → N/A |
| TotalOperandsCheck | 0/3 → 3/3 | N/A → N/A |
| TotalOperatorsCheck | 0/3 → 3/3 | N/A → N/A |

N/A means the compiled class contains no conditional branches. The missing wrapper classes and registration methods are now exercised. Full line and branch coverage does not imply an absence of faults. Raw check-level JaCoCo CSVs are included.

### Mutation testing (PIT Maven)

PIT 1.30.2 with the JUnit 5 plugin 1.2.2 was run on the same Del1 and Del2 check classes with the same default mutators and original vs improved white-box test suites. The JVM used Mockito's Java agent to avoid self-attachment issues in the test environment.

| Measurement | Original tests | Improved tests |
|---|---:|---:|
| Generated mutations | 52 | 52 |
| Killed | 38 | 52 |
| Survived | 0 | 0 |
| No coverage | 14 | 0 |
| Timed out / other errors | 0 | 0 |
| Mutation score | 73.08% | 100% |
| Test strength (covered mutants only) | 100% | 100% |

The improvement is 14 additional killed mutants and 26.92 percentage points of mutation score. All 14 previously uncovered mutants now execute and are detected. Six were in HalsteadBaseCheck; eight were in the four count wrapper classes (two per wrapper). The individual mutation CSVs and PIT output summaries are included. These results apply only to the specified default mutation operators and selected metric classes, not all conceivable defects.

Both measurements used the same dependency configuration and the Mockito subclass mock-maker for the existing interface mocks. The baseline excluded the newly added HalsteadCountsImprovementTest; the improved run included it. To reproduce the baseline, temporarily exclude that test in a disposable copy of the project before a clean test-compile and PIT run. Do not remove the new test from the submission.

## 5. Class testing discussion

Instead of testing each method separately with a newly constructed object, class testing would exercise realistic sequences on the same check instance: beginTree → visitToken (zero or many times) → finishTree → beginTree again. The object transitions from initialized to accumulating tokens to emitting a result, then resets. A transition-based suite could combine several isolated method tests into fewer lifecycle scenarios, but it would still need tests for each significant token category and exceptional path. It can reveal state-dependent faults, including stale counters, stale distinct-token sets and inappropriate behavior after reset, that isolated method tests can miss. Stateful interactions with Checker and TreeWalker would also be relevant. No separate class-testing exercise was performed.

## 6. Reproduction and submission

Full Maven suite: 44 tests discovered, 42 passed, 2 skipped (the pre-existing disabled Quiz2 demonstrations), 0 failures and 0 errors. Both white-box and black-box tests completed successfully.

Use a Java 21 **JDK** and Maven, from the repo root:

```powershell
cd test
mvn clean test
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

If Mockito reports a self-attachment problem, after Maven downloads the dependencies, set the Java agent in PowerShell (default Maven repository location):

```powershell
$env:JAVA_TOOL_OPTIONS = "-javaagent:`"$env:USERPROFILE/.m2/repository/org/mockito/mockito-core/5.14.2/mockito-core-5.14.2.jar`""
mvn test-compile org.pitest:pitest-maven:mutationCoverage
Remove-Item Env:JAVA_TOOL_OPTIONS
```

For just the black-box tests, run `mvn "-Dtest=Del3.BlackboxEngineTest" test`. For white-box-only coverage, run `mvn clean "-Dtest=Del1.*Test,Del2.*Test" test`. JaCoCo HTML: `test/target/site/jacoco/index.html`. PIT HTML: `test/target/pit-reports/index.html`.

In Eclipse, import the existing Maven project from the test folder, update Maven dependencies, open `src/test/resources/Del3/fixtures/Increment.java`, then run `Del3.BlackboxTestEngine` under `src/main/java` as a Java Application (working directory: the test project; no arguments needed). Keep the fixture editor and Console visible together. Save your own screenshot as `Del3/blackbox-eclipse.png` and commit it. This screenshot is required and cannot be substituted with a fabricated image or a terminal-only screenshot.

