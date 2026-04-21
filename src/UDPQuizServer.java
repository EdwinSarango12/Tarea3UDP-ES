import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UDPQuizServer {
    private static final int SERVER_PORT = 1234;
    private static final int BUFFER_SIZE = 2048;
    private static final List<QuizQuestion> QUESTIONS = QuestionBank.getQuestions();
    private static final Map<String, ClientSession> SESSIONS = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Servidor UDP iniciado en puerto " + SERVER_PORT);
        try (DatagramSocket socket = new DatagramSocket(SERVER_PORT)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            while (true) {
                DatagramPacket incoming = new DatagramPacket(buffer, buffer.length);
                socket.receive(incoming);

                String msg = new String(incoming.getData(), 0, incoming.getLength(), StandardCharsets.UTF_8).trim();
                String clientKey = incoming.getAddress().getHostAddress() + ":" + incoming.getPort();
                String response = handleMessage(clientKey, msg);

                byte[] data = response.getBytes(StandardCharsets.UTF_8);
                InetAddress address = incoming.getAddress();
                int port = incoming.getPort();
                DatagramPacket outgoing = new DatagramPacket(data, data.length, address, port);
                socket.send(outgoing);
            }
        } catch (Exception e) {
            System.err.println("Error en servidor UDP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String handleMessage(String clientKey, String msg) {
        ClientSession session = SESSIONS.computeIfAbsent(clientKey, k -> new ClientSession());

        if ("START".equalsIgnoreCase(msg)) {
            session.currentQuestion = 0;
            session.score = 0;
            return buildQuestionPayload(session.currentQuestion);
        }

        if (msg.startsWith("ANSWER|")) {
            String[] parts = msg.split("\\|");
            if (parts.length != 3) {
                return "ERROR|Formato invalido de respuesta.";
            }

            int qIndex;
            try {
                qIndex = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                return "ERROR|Indice de pregunta invalido.";
            }

            if (qIndex < 0 || qIndex >= QUESTIONS.size()) {
                return "ERROR|Pregunta fuera de rango.";
            }

            String optionLetter = parts[2].toUpperCase();
            int optionIndex = optionLetter.charAt(0) - 'A';
            QuizQuestion question = QUESTIONS.get(qIndex);
            boolean isCorrect = optionIndex == question.getCorrectOptionIndex();

            if (isCorrect) {
                session.score++;
            }

            session.currentQuestion = qIndex + 1;
            String correctLetter = String.valueOf((char) ('A' + question.getCorrectOptionIndex()));
            String result = "RESULT|" + (isCorrect ? "CORRECTA" : "INCORRECTA") + "|RESPUESTA_CORRECTA=" + correctLetter;

            if (session.currentQuestion < QUESTIONS.size()) {
                return result + "|" + buildQuestionPayload(session.currentQuestion);
            }

            return result + "|END|PUNTAJE=" + session.score + "/" + QUESTIONS.size();
        }

        return "ERROR|Comando no reconocido. Usa START o ANSWER|indice|opcion";
    }

    private static String buildQuestionPayload(int index) {
        QuizQuestion q = QUESTIONS.get(index);
        return "QUESTION|" + index + "|" + q.getStatement() + "|" + String.join("|", q.getOptions());
    }

    private static class ClientSession {
        int currentQuestion;
        int score;
    }
}
