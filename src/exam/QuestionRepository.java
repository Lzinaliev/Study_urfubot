package exam;

import java.util.ArrayList;
import java.util.List;

public class QuestionRepository {
    private final List<Question> questions;

    public QuestionRepository() {
        this(createExamQuestions());
    }

    public QuestionRepository(List<Question> questions) {
        if (questions == null) {
            throw new IllegalArgumentException("Список вопросов не может быть null");
        }
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Список вопросов не может быть пустым");
        }
        for (Question question : questions) {
            if (question == null) {
                throw new IllegalArgumentException("Список вопросов не может содержать null");
            }
        }

        this.questions = List.copyOf(questions);
    }

    private static List<Question> createExamQuestions() {
        List<Question> result = new ArrayList<>();

        result.add(new Question(
                "Что делает компилятор Java?",
                "переводит исходный код в байт-код"
        ));

        result.add(new Question(
                "Какое ключевое слово используется для создания объекта класса?",
                "new"
        ));

        result.add(new Question(
                "Какой примитивный тип Java используется для 32-битных целых чисел?",
                "int"
        ));

        result.add(new Question(
                "Как называется точка входа в Java-программу?",
                "main"
        ));

        result.add(new Question(
                "Какое ключевое слово означает наследование класса?",
                "extends"
        ));

        result.add(new Question(
                "Какой модификатор доступа делает член класса доступным только внутри этого класса?",
                "private"
        ));

        result.add(new Question(
                "Как называется интерфейс коллекции, хранящей уникальные элементы?",
                "set"
        ));

        result.add(new Question(
                "Какое исключение возникает при обращении к несуществующему индексу массива?",
                "ArrayIndexOutOfBoundsException"
        ));

        return result;
    }

    public Question getQuestion(int index) {
        if (index < 0 || index >= questions.size()) {
            throw new IndexOutOfBoundsException(
                    "Номер вопроса вне диапазона: " + index + ", всего вопросов: " + questions.size()
            );
        }

        return questions.get(index);
    }

    public int getQuestionCount() {
        return questions.size();
    }
}
