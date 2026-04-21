import java.util.List;

public final class QuestionBank {
    private QuestionBank() {
    }

    public static List<QuizQuestion> getQuestions() {
        return List.of(
                new QuizQuestion(
                        "1) ¿Que modelo de ciclo de vida entrega valor en iteraciones cortas?",
                        new String[]{"A) Cascada", "B) Incremental", "C) Big Bang", "D) V-Model"},
                        1
                ),
                new QuizQuestion(
                        "2) ¿Que practica reduce errores de integracion frecuentes?",
                        new String[]{"A) Integracion Continua", "B) Documentacion tardia", "C) Deploy manual", "D) Pruebas al final"},
                        0
                ),
                new QuizQuestion(
                        "3) ¿Que artefacto prioriza trabajo en Scrum?",
                        new String[]{"A) Burndown", "B) Product Backlog", "C) Sprint Review", "D) Release Notes"},
                        1
                ),
                new QuizQuestion(
                        "4) ¿Que principio mejora mantenibilidad de codigo?",
                        new String[]{"A) Duplicar logica", "B) DRY", "C) Hardcodear valores", "D) Evitar pruebas"},
                        1
                )
        );
    }
}
