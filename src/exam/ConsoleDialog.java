package exam;

import java.io.PrintStream;
import java.util.Scanner;

public class ConsoleDialog {
    private final ExamDialog examDialog;
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleDialog(ExamDialog examDialog, Scanner scanner, PrintStream out) {
        if (examDialog == null) {
            throw new IllegalArgumentException("Диалог не может быть null");
        }
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner не может быть null");
        }
        if (out == null) {
            throw new IllegalArgumentException("Поток вывода не может быть null");
        }

        this.examDialog = examDialog;
        this.scanner = scanner;
        this.out = out;
    }

    public void start() {
        print(examDialog.getGreeting());
        print(examDialog.askNextQuestion());

        while (scanner.hasNextLine()) {
            String userInput = scanner.nextLine();

            DialogResponse response = examDialog.handleUserInput(userInput);
            print(response.getMessage());

            if (response.isFinished()) {
                return;
            }
        }

        print(examDialog.getFarewell());
    }

    private void print(String message) {
        out.println(message);
    }
}
