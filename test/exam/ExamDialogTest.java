package exam;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ExamDialogTest {
    private ExamDialogTest() {
    }

    public static void run(TestRunner runner) {
        runner.test("ExamDialog отклоняет null вместо хранилища", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new ExamDialog(null),
                        "ожидалась ошибка для null-хранилища"
                ));

        runner.test("ExamDialog приветствует и упоминает команды", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            String greeting = dialog.getGreeting();

            TestAssert.assertTrue(greeting.contains("Здравствуйте"), "приветствие должно присутствовать");
            TestAssert.assertTrue(greeting.contains("\\help"), "приветствие должно объяснять \\help");
            TestAssert.assertTrue(greeting.contains("\\exit"), "приветствие должно объяснять \\exit");
        });

        runner.test("ExamDialog выдаёт вопросы по кругу", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();

            TestAssert.assertEquals("Вопрос 1", dialog.askNextQuestion(), "первый вопрос");
            TestAssert.assertEquals("Вопрос 2", dialog.askNextQuestion(), "второй вопрос");
            TestAssert.assertEquals("Вопрос 1", dialog.askNextQuestion(), "вопросы должны повторяться");
        });

        runner.test("ExamDialog засчитывает правильный ответ", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();

            DialogResponse response = dialog.handleUserInput("один");

            TestAssert.assertTrue(response.isCorrect(), "ответ должен быть засчитан");
            TestAssert.assertFalse(response.isFinished(), "диалог должен продолжаться");
            TestAssert.assertTrue(response.getMessage().contains("Верно"), "должно быть подтверждение");
            assertStatistics(dialog, 1, 1);
            TestAssert.assertTrue(
                    response.getMessage().contains("Вопрос 2"),
                    "после ответа должен следовать новый вопрос"
            );
        });

        runner.test("ExamDialog оценивает следующий ответ уже на новый вопрос", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();

            dialog.handleUserInput("один");
            DialogResponse second = dialog.handleUserInput("два");

            TestAssert.assertTrue(second.isCorrect(), "второй ответ относится ко второму вопросу");
            assertStatistics(dialog, 2, 2);
        });

        runner.test("ExamDialog показывает правильный ответ при ошибке", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();

            DialogResponse response = dialog.handleUserInput("неправильно");

            TestAssert.assertFalse(response.isCorrect(), "ответ не должен быть засчитан");
            TestAssert.assertTrue(
                    response.getMessage().contains("Правильный ответ: один"),
                    "должен быть показан правильный ответ"
            );
            assertStatistics(dialog, 1, 0);
        });

        runner.test("ExamDialog принимает ответ с лишними пробелами и в другом регистре", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();

            DialogResponse response = dialog.handleUserInput("  ОДИН  ");

            TestAssert.assertTrue(response.isCorrect(), "нормализованный ответ должен засчитываться");
        });

        runner.test("ExamDialog не считает пустой ввод ответом", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();

            DialogResponse blank = dialog.handleUserInput("   ");
            DialogResponse empty = dialog.handleUserInput("");
            DialogResponse nullInput = dialog.handleUserInput(null);

            TestAssert.assertFalse(blank.isCorrect(), "пробелы не являются ответом");
            TestAssert.assertFalse(empty.isCorrect(), "пустая строка не является ответом");
            TestAssert.assertFalse(nullInput.isCorrect(), "null не является ответом");
            TestAssert.assertTrue(blank.getMessage().contains("Вопрос 1"), "вопрос должен повториться");
            TestAssert.assertTrue(empty.getMessage().contains("Вопрос 1"), "вопрос должен повториться и для пустой строки");
            TestAssert.assertTrue(nullInput.getMessage().contains("Вопрос 1"), "вопрос должен повториться и для null");
            assertStatistics(dialog, 0, 0);
        });

        runner.test("ExamDialog обрабатывает пустой ввод до первого вопроса", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();

            DialogResponse response = dialog.handleUserInput("");

            TestAssert.assertFalse(response.isCorrect(), "отвечать не на что");
            TestAssert.assertTrue(response.getMessage().contains("введите ответ"), "должна быть подсказка");
            assertStatistics(dialog, 0, 0);
        });

        runner.test("ExamDialog по \\help не меняет текущий вопрос и статистику", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();

            DialogResponse help = dialog.handleUserInput("\\help");

            TestAssert.assertFalse(help.isCorrect(), "справка не является ответом");
            TestAssert.assertFalse(help.isFinished(), "справка не завершает диалог");
            TestAssert.assertTrue(help.getMessage().contains("Как со мной взаимодействовать"), "текст справки");
            TestAssert.assertTrue(help.getMessage().contains("Вопрос 1"), "текущий вопрос должен повториться");
            assertStatistics(dialog, 0, 0);

            DialogResponse answer = dialog.handleUserInput("один");
            TestAssert.assertTrue(answer.isCorrect(), "ответ после справки относится к тому же вопросу");
        });

        runner.test("ExamDialog понимает команды в любом регистре и с пробелами", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();

            DialogResponse help = dialog.handleUserInput("  \\HELP  ");
            TestAssert.assertTrue(
                    help.getMessage().contains("Как со мной взаимодействовать"),
                    "\\HELP должен сработать"
            );

            DialogResponse exit = dialog.handleUserInput("\\Exit ");
            TestAssert.assertTrue(exit.isFinished(), "\\Exit должен завершать диалог");
        });

        runner.test("ExamDialog показывает справку до первого вопроса", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();

            DialogResponse help = dialog.handleUserInput("\\help");

            TestAssert.assertTrue(
                    help.getMessage().contains("Как со мной взаимодействовать"),
                    "справка доступна сразу"
            );
            TestAssert.assertFalse(help.isFinished(), "справка не завершает диалог");
        });

        runner.test("ExamDialog завершает диалог по \\exit", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();
            dialog.handleUserInput("один");

            DialogResponse response = dialog.handleUserInput("\\exit");

            TestAssert.assertTrue(response.isFinished(), "диалог должен быть завершён");
            TestAssert.assertFalse(response.isCorrect(), "выход не является ответом");
            TestAssert.assertTrue(response.getMessage().contains("До свидания"), "должно быть прощание");
            TestAssert.assertTrue(
                    response.getMessage().contains("Отвечено вопросов: 1, правильных ответов: 1."),
                    "перед выходом показывается статистика"
            );
        });

        runner.test("ExamDialog можно завершить до первого вопроса", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();

            DialogResponse response = dialog.handleUserInput("\\exit");

            TestAssert.assertTrue(response.isFinished(), "диалог должен быть завершён");
            assertStatistics(dialog, 0, 0);
        });

        runner.test("ExamDialog не принимает ответ до первого вопроса", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();

            DialogResponse response = dialog.handleUserInput("один");

            TestAssert.assertFalse(response.isCorrect(), "отвечать не на что");
            TestAssert.assertTrue(response.getMessage().contains("Сначала получите вопрос"), "подсказка");
            assertStatistics(dialog, 0, 0);

            dialog.askNextQuestion();
            DialogResponse next = dialog.handleUserInput("один");
            TestAssert.assertTrue(next.isCorrect(), "после подсказки диалог должен продолжиться");
        });

        runner.test("ExamDialog ведёт статистику по нескольким ответам", () -> {
            ExamDialog dialog = dialogWithTwoQuestions();
            dialog.askNextQuestion();
            dialog.handleUserInput("один");
            dialog.handleUserInput("неправильно");

            assertStatistics(dialog, 2, 1);
        });

        runner.test("ExamDialog не пишет в консоль", () -> {
            PrintStream original = System.out;
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try {
                System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
                ExamDialog dialog = dialogWithTwoQuestions();
                dialog.getGreeting();
                dialog.getHelp();
                dialog.askNextQuestion();
                dialog.handleUserInput("один");
                dialog.handleUserInput("\\help");
                dialog.handleUserInput("\\exit");
            } finally {
                System.setOut(original);
            }

            TestAssert.assertEquals(
                    "",
                    buffer.toString(StandardCharsets.UTF_8),
                    "логика не должна зависеть от консольного вывода"
            );
        });

        runner.test("Два ExamDialog с общим хранилищем не мешают друг другу", () -> {
            QuestionRepository repository = questionRepository();
            ExamDialog first = new ExamDialog(repository);
            ExamDialog second = new ExamDialog(repository);

            TestAssert.assertEquals("Вопрос 1", first.askNextQuestion(), "первый диалог начинает с начала");
            TestAssert.assertEquals("Вопрос 1", second.askNextQuestion(), "второй диалог тоже с начала");

            first.handleUserInput("один");

            assertStatistics(first, 1, 1);
            assertStatistics(second, 0, 0);
            TestAssert.assertTrue(
                    second.handleUserInput("один").isCorrect(),
                    "второй пользователь всё ещё отвечает на первый вопрос"
            );
            TestAssert.assertEquals(2, repository.getQuestionCount(), "хранилище не должно меняться");
        });
    }

    private static void assertStatistics(ExamDialog dialog, int total, int correct) {
        TestAssert.assertEquals(
                "Отвечено вопросов: " + total + ", правильных ответов: " + correct + ".",
                dialog.getStatistics(),
                "статистика диалога"
        );
    }

    private static ExamDialog dialogWithTwoQuestions() {
        return new ExamDialog(questionRepository());
    }

    private static QuestionRepository questionRepository() {
        return new QuestionRepository(List.of(
                new Question("Вопрос 1", "один"),
                new Question("Вопрос 2", "два")
        ));
    }
}
