package sharon.app.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import sharon.app.config.AppConfig;

public final class QrCodePublisher {

    public static final String QUEUE = "qrcode";
    private static final int CONFIRM_TIMEOUT_MS = 5000;

    public void publier(int patientId) {
        if (patientId <= 0) {
            throw new IllegalArgumentException("L'identifiant patient doit etre positif");
        }

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(setting("rabbitmq.host", "RABBITMQ_HOST", "localhost"));
        factory.setPort(port());
        factory.setUsername(setting("rabbitmq.user", "RABBITMQ_USER", "guest"));
        factory.setPassword(setting("rabbitmq.password", "RABBITMQ_PASSWORD", "guest"));
        factory.setConnectionTimeout(CONFIRM_TIMEOUT_MS);

        byte[] message = ("{\"patientId\":" + patientId + "}").getBytes(StandardCharsets.UTF_8);
        AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .deliveryMode(2)
                .build();

        try (Connection connection = factory.newConnection("gestion-patients-producer");
             Channel channel = connection.createChannel()) {
            channel.queueDeclare(QUEUE, true, false, false, null);
            channel.confirmSelect();
            channel.basicPublish("", QUEUE, properties, message);
            channel.waitForConfirmsOrDie(CONFIRM_TIMEOUT_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Publication RabbitMQ interrompue", e);
        } catch (IOException | TimeoutException e) {
            throw new IllegalStateException("Impossible de publier le QR code dans RabbitMQ", e);
        }
    }

    private static int port() {
        String value = setting("rabbitmq.port", "RABBITMQ_PORT", "5672");
        try {
            int port = Integer.parseInt(value);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("port hors limites");
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("rabbitmq.port doit etre compris entre 1 et 65535", e);
        }
    }

    private static String setting(String property, String environment, String fallback) {
        String value = System.getenv(environment);
        return value == null || value.isBlank()
                ? AppConfig.get(property, fallback)
                : value.trim();
    }
}
