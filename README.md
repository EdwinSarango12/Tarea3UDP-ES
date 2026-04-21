# Tarea 3: Sistema de Cuestionario Cliente-Servidor mediante UDP con JavaFX

Este proyecto implementa una arquitectura cliente-servidor basada en el protocolo UDP orientada a un cuestionario interactivo sobre Desarrollo de Software. La aplicación cuenta con un servidor central que administra las preguntas y evalúa las respuestas, junto con un cliente gráfico desarrollado en JavaFX para la interacción con el usuario final.

## Características Principales

*   **Comunicación UDP:** Uso de `DatagramSocket` y `DatagramPacket` para el intercambio de mensajes rápidos y sin conexión entre el cliente y el servidor.
*   **Interfaz Gráfica en JavaFX:** El cliente proporciona una experiencia visual intuitiva con botones, opciones de selección (RadioButtons) y alertas, asegurando que la aplicación no se bloquee gracias al uso de hilos secundarios (`Platform.runLater`).
*   **Sesiones de Evaluación Concurrentes:** El servidor mantiene un modelo basado en estados por la combinación de *IP:Puerto* de cada cliente, permitiendo que varios usuarios resuelvan el cuestionario de manera simultánea sin cruzar datos.
*   **Banco de Preguntas Temático:** Un repositorio de preguntas vinculadas al Desarrollo de Software, encapsulando enunciados, opciones y validaciones.

## Estructura del Proyecto

1.  **`UDPQuizServer.java`:** El servidor UDP que se pone a la escucha en el puerto `1234`. Procesa comandos como `START` (para iniciar el cuestionario) y `ANSWER` (para recibir y evaluar una opción). Genera la retroalimentación inmediata, incluyendo el puntaje finalizado.
2.  **`UDPQuizClientApp.java`:** La aplicación de escritorio JavaFX. Presenta la interfaz para presionar el botón "Iniciar", seleccionar una entre cuatro opciones para cada pregunta y enviar la respuesta. Procesa el formato de mensajes estructurados (separados por `|`) enviados por el servidor.
3.  **`QuestionBank.java` y `QuizQuestion.java`:** Clases modelo que definen y almacenan las preguntas sobre Desarrollo de Software que se distribuyen.

## Requisitos del Sistema e Instalación

*   **Java DK (JDK 11 o superior):** Esencial para la compilación y ejecución.
*   **JavaFX:** Necesario para el entorno de ventanas del cliente (incluido típicamente en distribuciones como Liberica JDK o configurable mediante módulos de sistema).

## Ejecución del Proyecto

1.  **Levantar el Servidor UDP:** Ejecuta la clase `UDPQuizServer.java`. Observarás el mensaje "Servidor UDP iniciado en puerto 1234".
2.  **Iniciar el Cliente(s):** Ejecuta la clase `UDPQuizClientApp.java`. Aparecerá la ventana de la interfaz gráfica.
3.  **Interactuar:**
    *   Haz clic en "Iniciar" para comenzar la sesión y recibir la primera pregunta.
    *   Selecciona las respuestas correctas.
    *   Haz clic en "Enviar respuesta" y observa la validación (Correcta o Incorrecta) enviada por el servidor.
    *   Al concluir, verás tu calificación final en la interfaz.

## Autor
Edwin Sarango - Práctica Académica de Redes y Protocolos de Comunicación.
