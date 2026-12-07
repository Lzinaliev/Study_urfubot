package exam;

public final class DialogResponse {
    private final String message;
    private final boolean correct;
    private final boolean finished;

    public DialogResponse(String message, boolean correct) {
        this(message, correct, false);
    }

    public DialogResponse(String message, boolean correct, boolean finished) {
        this.message = message;
        this.correct = correct;
        this.finished = finished;
    }

    public String getMessage() {
        return message;
    }

    public boolean isCorrect() {
        return correct;
    }

    public boolean isFinished() {
        return finished;
    }
}
