package exam;

public class ExamDialog {
    private static final String HELP_COMMAND = "\\help";
    private static final String EXIT_COMMAND = "\\exit";

    private final QuestionRepository questionRepository;
    private Question currentQuestion;
    private int nextQuestionIndex;
    private int correctAnswers;
    private int totalAnswers;

    public ExamDialog(QuestionRepository questionRepository) {
        if (questionRepository == null) {
            throw new IllegalArgumentException("Хранилище вопросов не может быть null");
        }

        this.questionRepository = questionRepository;
    }

    public String getGreeting() {
        return """
                Здравствуйте! Я бот для подготовки к экзамену.

                Я задаю вопросы из экзаменационного билета и проверяю ваши ответы.
                Просто введите ответ и отправьте его.

                В любой момент можно ввести команду \\help, чтобы снова увидеть справку,
                или \\exit, чтобы завершить работу.
                """;
    }

    public String getHelp() {
        return """
                Как со мной взаимодействовать:

                1. Я задаю вопрос по материалу экзамена.
                2. Вы вводите ответ.
                3. Я сообщаю, верен ли ответ, и при необходимости показываю правильный.
                4. После этого задаю следующий вопрос.

                Команды:
                \\help — показать справку;
                \\exit — завершить работу;
                любой другой текст — считать его ответом на текущий вопрос.
                """;
    }

    public String askNextQuestion() {
        currentQuestion = questionRepository.getQuestion(nextQuestionIndex);
        nextQuestionIndex = (nextQuestionIndex + 1) % questionRepository.getQuestionCount();
        return currentQuestion.getText();
    }

    public DialogResponse handleUserInput(String userInput) {
        if (userInput == null || userInput.isBlank()) {
            String hint = "Пожалуйста, введите ответ или команду \\help.";
            String question = repeatCurrentQuestion();
            return new DialogResponse(question.isEmpty() ? hint : hint + "\n" + question, false);
        }

        String input = userInput.trim();

        if (HELP_COMMAND.equalsIgnoreCase(input)) {
            return new DialogResponse(getHelp() + "\n" + repeatCurrentQuestion(), false);
        }

        if (EXIT_COMMAND.equalsIgnoreCase(input)) {
            return new DialogResponse(getFarewell(), false, true);
        }

        if (currentQuestion == null) {
            return new DialogResponse("Сначала получите вопрос.", false);
        }

        totalAnswers++;

        if (currentQuestion.isCorrect(input)) {
            correctAnswers++;
            return new DialogResponse(
                    "Верно!\n" + getStatistics() + "\n\n" + askNextQuestion(),
                    true
            );
        }

        return new DialogResponse(
                "Неверно. Правильный ответ: " + currentQuestion.getCorrectAnswer()
                        + "\n" + getStatistics() + "\n\n" + askNextQuestion(),
                false
        );
    }

    public String getStatistics() {
        return "Отвечено вопросов: " + totalAnswers
                + ", правильных ответов: " + correctAnswers + ".";
    }

    public String getFarewell() {
        return "До свидания! " + getStatistics();
    }

    private String repeatCurrentQuestion() {
        if (currentQuestion == null) {
            return "";
        }
        return "Повторяю вопрос:\n" + currentQuestion.getText();
    }
}
