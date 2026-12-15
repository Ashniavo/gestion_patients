package sharon.qr;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {

    public final String rabbitHost;
    public final int rabbitPort;
    public final String rabbitUser;
    public final String rabbitPassword;
    public final Path repertoire;
    public final String urlPhp;
    public final int taille;

    private Config(String rabbitHost, int rabbitPort, String rabbitUser, String rabbitPassword,
                   Path repertoire, String urlPhp, int taille) {
        this.rabbitHost = rabbitHost;
        this.rabbitPort = rabbitPort;
        this.rabbitUser = rabbitUser;
        this.rabbitPassword = rabbitPassword;
        this.repertoire = repertoire;
        this.urlPhp = urlPhp;
        this.taille = taille;
    }

    public static Config charger(Path fichier) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        String rabbitHost = obligatoire(properties, "rabbitmq.host", "RABBITMQ_HOST");
        int rabbitPort = entier(properties, "rabbitmq.port", "RABBITMQ_PORT", 5672);
        if (rabbitPort < 1 || rabbitPort > 65535) {
            throw new IllegalArgumentException("rabbitmq.port doit etre compris entre 1 et 65535");
        }
        String rabbitUser = obligatoire(properties, "rabbitmq.user", "RABBITMQ_USER");
        String rabbitPassword = obligatoire(properties, "rabbitmq.password", "RABBITMQ_PASSWORD");

        String urlPhp = obligatoire(properties, "url.php");
        if (!urlPhp.contains("{id}")) {
            throw new IllegalArgumentException("url.php doit contenir {id}");
        }
        validerUrl(urlPhp.replace("{id}", "1"), "url.php");

        int taille = entier(properties, "taille", 300);
        if (taille < 100 || taille > 2000) {
            throw new IllegalArgumentException("taille doit etre comprise entre 100 et 2000");
        }

        return new Config(rabbitHost, rabbitPort, rabbitUser, rabbitPassword,
                Path.of(obligatoire(properties, "repertoire")), urlPhp, taille);
    }

    public String urlPourPatient(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant patient doit etre positif");
        }
        return urlPhp.replace("{id}", String.valueOf(id));
    }

    private static String obligatoire(Properties properties, String cle) {
        String valeur = properties.getProperty(cle);
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Propriete manquante : " + cle);
        }
        return valeur.trim();
    }

    private static String obligatoire(Properties properties, String cle, String environnement) {
        String valeur = System.getenv(environnement);
        if (valeur != null && !valeur.isBlank()) {
            return valeur.trim();
        }
        return obligatoire(properties, cle);
    }

    private static void validerUrl(String valeur, String cle) {
        try {
            URI uri = URI.create(valeur);
            String scheme = uri.getScheme();
            if (!uri.isAbsolute() || uri.getHost() == null
                    || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                throw new IllegalArgumentException(cle + " doit etre une URL HTTP(S) absolue");
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("URL invalide pour " + cle, e);
        }
    }

    private static int entier(Properties properties, String cle, int defaut) {
        String valeur = properties.getProperty(cle);
        if (valeur == null || valeur.isBlank()) {
            return defaut;
        }
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(cle + " doit etre un entier valide", e);
        }
    }

    private static int entier(Properties properties, String cle, String environnement, int defaut) {
        String valeur = System.getenv(environnement);
        if (valeur == null || valeur.isBlank()) {
            valeur = properties.getProperty(cle);
        }
        if (valeur == null || valeur.isBlank()) {
            return defaut;
        }
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(cle + " doit etre un entier valide", e);
        }
    }
}
