package exam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class QuestionRepositoryTest {
    private QuestionRepositoryTest() {
    }

    public static void run(TestRunner runner) {
        runner.test("QuestionRepository по умолчанию содержит вопросы", () -> {
            QuestionRepository repository = new QuestionRepository();
            Set<String> texts = new HashSet<>();

            TestAssert.assertTrue(repository.getQuestionCount() > 0, "должен быть хотя бы один вопрос");
            for (int i = 0; i < repository.getQuestionCount(); i++) {
                Question question = repository.getQuestion(i);
                TestAssert.assertTrue(!question.getText().isBlank(), "текст вопроса не должен быть пустым");
                TestAssert.assertTrue(
                        !question.getCorrectAnswer().isBlank(),
                        "правильный ответ не должен быть пустым"
                );
                texts.add(question.getText());
            }

            TestAssert.assertEquals(
                    repository.getQuestionCount(),
                    texts.size(),
                    "вопросы не должны повторяться"
            );
        });

        runner.test("QuestionRepository возвращает вопросы в заданном порядке", () -> {
            QuestionRepository repository = new QuestionRepository(List.of(
                    new Question("Первый", "1"),
                    new Question("Второй", "2")
            ));

            TestAssert.assertEquals(2, repository.getQuestionCount(), "количество вопросов");
            TestAssert.assertEquals("Первый", repository.getQuestion(0).getText(), "вопрос 0");
            TestAssert.assertEquals("Второй", repository.getQuestion(1).getText(), "вопрос 1");
        });

        runner.test("QuestionRepository не зависит от внешнего списка", () -> {
            List<Question> source = new ArrayList<>();
            source.add(new Question("Первый", "1"));

            QuestionRepository repository = new QuestionRepository(source);
            source.add(new Question("Второй", "2"));

            TestAssert.assertEquals(1, repository.getQuestionCount(), "внешнее изменение не должно влиять");
            TestAssert.assertEquals("Первый", repository.getQuestion(0).getText(), "вопрос 0");
        });

        runner.test("QuestionRepository отклоняет пустой список", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new QuestionRepository(List.of()),
                        "пустая база вопросов должна быть ошибкой"
                ));

        runner.test("QuestionRepository отклоняет null вместо списка", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new QuestionRepository(null),
                        "null вместо списка должен быть ошибкой"
                ));

        runner.test("QuestionRepository отклоняет null вместо вопроса", () ->
                TestAssert.assertThrows(
                        IllegalArgumentException.class,
                        () -> new QuestionRepository(Arrays.asList(new Question("Один", "1"), null)),
                        "null-элемент должен быть ошибкой"
                ));

        runner.test("QuestionRepository проверяет границы индекса", () -> {
            QuestionRepository repository = new QuestionRepository(List.of(new Question("Один", "1")));

            TestAssert.assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> repository.getQuestion(-1),
                    "отрицательный индекс"
            );
            TestAssert.assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> repository.getQuestion(1),
                    "индекс за концом списка"
            );
        });
    }
}
