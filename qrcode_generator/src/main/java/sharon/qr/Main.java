package sharon.qr;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.google.zxing.WriterException;

public final class Main {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private Main() {}

    public static void main(String[] args) {
        Path configPath = Path.of("qrcode.properties");
        boolean once = false;
        boolean configProvided = false;
        for (String arg : args) {
            if ("--once".equals(arg)) {
                once = true;
            } else if (arg.startsWith("--")) {
                System.err.println("Option inconnue : " + arg);
                System.exit(1);
                return;
            } else if (configProvided) {
                System.err.println("Un seul fichier de configuration peut etre indique.");
                System.exit(1);
                return;
            } else {
                configPath = Path.of(arg);
                configProvided = true;
            }
        }

        Config config;
        try {
            config = Config.charger(configPath);
            Files.createDirectories(config.repertoire);
        } catch (IOException | IllegalArgumentException e) {
            logErreur("Configuration invalide (" + configPath + ") : " + e.getMessage());
            System.exit(1);
            return;
        }

        PatientClient client = new PatientClient(config.apiUrl, config.apiKey);
        QrCodeService qrCodes = new QrCodeService(config.repertoire, config.taille);
        boolean runOnce = once || config.intervalleSecondes == 0;
        log("Demarrage : repertoire=" + config.repertoire
                + ", intervalle=" + (runOnce ? "une passe" : config.intervalleSecondes + "s"));

        do {
            try {
                synchroniser(client, qrCodes, config);
            } catch (IOException | InterruptedException e) {
                logErreur("Synchronisation impossible : " + e.getMessage());
                if (runOnce) {
                    System.exit(2);
                    return;
                }
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    System.exit(130);
                    return;
                }
            }

            if (!runOnce) {
                try {
                    Thread.sleep(config.intervalleSecondes * 1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.exit(130);
                    return;
                }
            }
        } while (!runOnce);
    }

    private static void synchroniser(PatientClient client, QrCodeService qrCodes, Config config)
            throws IOException, InterruptedException {
        List<PatientData> patients = client.getAll();
        int crees = 0;
        int existants = 0;
        int erreurs = 0;

        for (PatientData patient : patients) {
            int id = patient.getId();
            if (id <= 0) {
                logErreur("Patient ignore : identifiant invalide");
                erreurs++;
                continue;
            }
            if (qrCodes.existe(id)) {
                existants++;
                continue;
            }
            try {
                Path qrPath = qrCodes.generer(id, config.urlPourPatient(id));
                log("QR code cree : " + qrPath);
                crees++;
            } catch (IOException | WriterException | IllegalArgumentException e) {
                logErreur("Generation impossible pour le patient " + id + " : " + e.getMessage());
                erreurs++;
            }
        }

        log(patients.size() + " patient(s) : " + crees + " cree(s), "
                + existants + " deja present(s), " + erreurs + " erreur(s)");
        if (erreurs > 0) {
            throw new IOException(erreurs + " QR code(s) n'ont pas pu etre generes");
        }
    }

    private static void log(String message) {
        System.out.println("[" + LocalTime.now().format(TIME_FORMAT) + "] " + message);
    }

    private static void logErreur(String message) {
        System.err.println("[" + LocalTime.now().format(TIME_FORMAT) + "] ERREUR : " + message);
    }
}
