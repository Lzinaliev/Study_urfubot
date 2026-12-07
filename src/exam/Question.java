package exam;

public final class Question {
    private final String text;
    private final String correctAnswer;

    public Question(String text, String correctAnswer) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Текст вопроса не может быть пустым");
        }
        if (correctAnswer == null || correctAnswer.isBlank()) {
            throw new IllegalArgumentException("Правильный ответ не может быть пустым");
        }

        this.text = text.trim();
        this.correctAnswer = normalize(correctAnswer);
    }

    public String getText() {
        return text;
    }

    public boolean isCorrect(String answer) {
        if (answer == null) {
            return false;
        }
        return correctAnswer.equalsIgnoreCase(normalize(answer));
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    private static String normalize(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }
}
