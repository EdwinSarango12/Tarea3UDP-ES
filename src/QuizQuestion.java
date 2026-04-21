public class QuizQuestion {
    private final String statement;
    private final String[] options;
    private final int correctOptionIndex;

    public QuizQuestion(String statement, String[] options, int correctOptionIndex) {
        this.statement = statement;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getStatement() {
        return statement;
    }

    public String[] getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }
}
