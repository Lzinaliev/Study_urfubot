package exam;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

public final class ConsoleDialogTest {
    private ConsoleDialogTest() {
    }

    public static void run(TestRunner runner) {
        runner.test("ConsoleDialog отклоняет null-аргументы", () -> {
            ExamDialog dialog = dialog();
            Scanner scanner = new Scanner("");

            TestAssert.assertThrows(
                    IllegalArgumentException.class,
                    () -> new ConsoleDialog(null, scanner, new PrintStream(new ByteArrayOutputStream())),
                    "null-диалог"
            );
            TestAssert.assertThrows(
                    IllegalArgumentException.class,
                    () -> new ConsoleDialog(dialog, null, new PrintStream(new ByteArrayOutputStream())),
                    "null-scanner"
            );
            TestAssert.assertThrows(
                    IllegalArgumentException.class,
                    () -> new ConsoleDialog(dialog, scanner, null),
                    "null-поток вывода"
            );
        });

        runner.test("ConsoleDialog проводит полный сценарий", () -> {
            String output = runSession("Париж\n\\help\nпариж\n\\exit\n");

            TestAssert.assertTrue(output.contains("Здравствуйте"), "должно быть приветствие");
            TestAssert.assertTrue(output.contains("Столица России?"), "должен быть первый вопрос");
            TestAssert.assertTrue(
                    output.contains("Неверно. Правильный ответ: Москва"),
                    "неверный ответ должен быть разобран"
            );
            TestAssert.assertTrue(
                    output.contains("Столица Франции?"),
                    "должен быть напечатан следующий вопрос"
            );
            TestAssert.assertTrue(output.contains("Как со мной взаимодействовать"), "должна быть справка");
            TestAssert.assertTrue(output.contains("Верно!"), "правильный ответ должен быть засчитан");
            TestAssert.assertTrue(output.contains("До свидания"), "должно быть прощание");
            TestAssert.assertTrue(
                    output.indexOf("Неверно") < output.indexOf("Столица Франции?"),
                    "следующий вопрос печатается после оценки ответа"
            );
        });

        runner.test("ConsoleDialog корректно завершается в конце ввода", () -> {
            String output = runSession("Москва\n");

            TestAssert.assertTrue(output.contains("Верно!"), "ответ должен быть обработан");
            TestAssert.assertTrue(output.contains("До свидания"), "при конце ввода печатается прощание");
            TestAssert.assertTrue(
                    output.contains("Отвечено вопросов: 1, правильных ответов: 1."),
                    "при конце ввода печатается статистика"
            );
        });

        runner.test("ConsoleDialog прекращает чтение после \\exit", () -> {
            String output = runSession("\\exit\nМосква\n");

            TestAssert.assertTrue(output.contains("До свидания"), "должно быть прощание");
            TestAssert.assertFalse(output.contains("Верно!"), "ввод после \\exit не должен обрабатываться");
            TestAssert.assertFalse(
                    output.contains("Столица Франции?"),
                    "следующий вопрос не должен печататься"
            );
        });
    }

    private static String runSession(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        try (Scanner scanner = new Scanner(input)) {
            new ConsoleDialog(dialog(), scanner, out).start();
        }

        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static ExamDialog dialog() {
        return new ExamDialog(new QuestionRepository(List.of(
                new Question("Столица России?", "Москва"),
                new Question("Столица Франции?", "Париж")
        )));
    }
}
