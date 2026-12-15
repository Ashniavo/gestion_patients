package sharon.qr;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.google.zxing.WriterException;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;

public final class QrCodeConsumer {

    public static final String QUEUE = "qrcode";

    private final Config config;
    private final QrCodeService qrCodes;

    public QrCodeConsumer(Config config) {
        this.config = config;
        this.qrCodes = new QrCodeService(config.repertoire, config.taille);
    }

    public void demarrer() throws IOException, TimeoutException, InterruptedException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(config.rabbitHost);
        factory.setPort(config.rabbitPort);
        factory.setUsername(config.rabbitUser);
        factory.setPassword(config.rabbitPassword);
        factory.setConnectionTimeout(5000);
        factory.setAutomaticRecoveryEnabled(true);

        try (Connection connection = factory.newConnection("qrcode-generator");
             Channel channel = connection.createChannel()) {
            channel.queueDeclare(QUEUE, true, false, false, null);
            channel.basicQos(1);
            channel.basicConsume(QUEUE, false, new DefaultConsumer(channel) {
                @Override
                public void handleDelivery(String consumerTag, Envelope envelope,
                                           AMQP.BasicProperties properties, byte[] body)
                        throws IOException {
                    traiter(channel, envelope.getDeliveryTag(), body);
                }
            });
            Main.log("En attente de messages sur la file " + QUEUE);
            while (connection.isOpen()) {
                Thread.sleep(1000);
            }
            throw new IOException("La connexion RabbitMQ a ete fermee");
        }
    }

    private void traiter(Channel channel, long deliveryTag, byte[] body) throws IOException {
        try {
            int patientId = lirePatientId(body);
            if (qrCodes.existe(patientId)) {
                Main.log("QR code deja present pour le patient " + patientId);
            } else {
                Main.log("QR code cree : "
                        + qrCodes.generer(patientId, config.urlPourPatient(patientId)));
            }
        } catch (IOException | WriterException | IllegalArgumentException | JsonParseException e) {
            Main.logErreur("Echec QR code, message remis dans la file : " + e.getMessage());
            channel.basicNack(deliveryTag, false, true);
            return;
        }
        channel.basicAck(deliveryTag, false);
    }

    static int lirePatientId(byte[] body) {
        final JsonElement json;
        try {
            json = JsonParser.parseString(new String(body, StandardCharsets.UTF_8));
        } catch (JsonSyntaxException e) {
            throw new IllegalArgumentException("Message JSON invalide", e);
        }
        if (!json.isJsonObject()) {
            throw new IllegalArgumentException("Le message doit etre un objet JSON");
        }
        JsonObject objet = json.getAsJsonObject();
        JsonElement id = objet.get("patientId");
        if (id == null || !id.isJsonPrimitive()) {
            throw new IllegalArgumentException("Le champ patientId est manquant ou invalide");
        }
        JsonPrimitive primitive = id.getAsJsonPrimitive();
        if (!primitive.isNumber()) {
            throw new IllegalArgumentException("patientId doit etre un entier");
        }
        try {
            int patientId = Integer.parseInt(primitive.getAsString());
            if (patientId <= 0) {
                throw new IllegalArgumentException("patientId doit etre positif");
            }
            return patientId;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("patientId doit etre un entier positif", e);
        }
    }
}
