package sharon.qr;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeoutException;

public final class Main {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private Main() {}

    public static void main(String[] args) {
        if (args.length > 1 || (args.length == 1 && args[0].startsWith("--"))) {
            logErreur("Usage : java -jar qrcode-generator.jar [fichier.properties]");
            System.exit(1);
            return;
        }

        Path configPath = args.length == 1 ? Path.of(args[0]) : Path.of("qrcode.properties");
        try {
            Config config = Config.charger(configPath);
            Files.createDirectories(config.repertoire);
            log("Demarrage du consumer RabbitMQ : " + QrCodeConsumer.QUEUE);
            new QrCodeConsumer(config).demarrer();
        } catch (IOException | TimeoutException e) {
            logErreur("Consumer indisponible : " + e.getMessage());
            System.exit(2);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logErreur("Consumer interrompu");
            System.exit(130);
        } catch (IllegalArgumentException e) {
            logErreur("Configuration invalide (" + configPath + ") : " + e.getMessage());
            System.exit(1);
        }
    }

    static void log(String message) {
        System.out.println("[" + LocalTime.now().format(TIME_FORMAT) + "] " + message);
    }

    static void logErreur(String message) {
        System.err.println("[" + LocalTime.now().format(TIME_FORMAT) + "] ERREUR : " + message);
    }
}
