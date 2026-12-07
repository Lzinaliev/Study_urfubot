package exam;

public final class TestSuite {
    private TestSuite() {
    }

    public static void main(String[] args) {
        TestRunner runner = new TestRunner();

        QuestionTest.run(runner);
        QuestionRepositoryTest.run(runner);
        ExamDialogTest.run(runner);
        ConsoleDialogTest.run(runner);

        System.exit(runner.finish());
    }
}
