package exam;

public final class QuestionTest {
    private QuestionTest() {
    }

    public static void run(TestRunner runner) {
        runner.test("Question отклоняет пустой текст", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new Question("   ", "ответ"),
                        "ожидалась ошибка для пустого текста"
                ));

        runner.test("Question отклоняет null вместо текста", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new Question(null, "ответ"),
                        "ожидалась ошибка для null-текста"
                ));

        runner.test("Question отклоняет пустой правильный ответ", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new Question("вопрос", "   "),
                        "ожидалась ошибка для пустого ответа"
                ));

        runner.test("Question отклоняет null вместо ответа", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new Question("вопрос", null),
                        "ожидалась ошибка для null-ответа"
                ));

        runner.test("Question нормализует текст и ответ", () -> {
            Question question = new Question("  Вопрос?  ", "  правильный   ответ  ");

            TestAssert.assertEquals("Вопрос?", question.getText(), "текст должен быть обрезан");
            TestAssert.assertEquals(
                    "правильный ответ",
                    question.getCorrectAnswer(),
                    "в ответе должны схлопнуться лишние пробелы"
            );
        });

        runner.test("Question принимает ответ в другом регистре", () -> {
            Question question = new Question("Вопрос?", "New");

            TestAssert.assertTrue(question.isCorrect("new"), "ответ должен сравниваться без учёта регистра");
        });

        runner.test("Question игнорирует пробелы вокруг и внутри ответа", () -> {
            Question question = new Question("Вопрос?", "программа, переводящая код");

            TestAssert.assertTrue(
                    question.isCorrect("  программа,   переводящая   код  "),
                    "лишние пробелы не должны мешать"
            );
        });

        runner.test("Question не считает неверный ответ правильным", () -> {
            Question question = new Question("Вопрос?", "new");

            TestAssert.assertFalse(question.isCorrect("old"), "неверный ответ не должен засчитываться");
        });

        runner.test("Question не принимает null и пустой ответ", () -> {
            Question question = new Question("Вопрос?", "new");

            TestAssert.assertFalse(question.isCorrect(null), "null не является ответом");
            TestAssert.assertFalse(question.isCorrect("   "), "пустой ввод не является ответом");
        });
    }
}
