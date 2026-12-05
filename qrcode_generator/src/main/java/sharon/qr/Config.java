package sharon.qr;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {

    public final String apiUrl;
    public final String apiKey;
    public final Path repertoire;
    public final String urlPhp;
    public final long intervalleSecondes;
    public final int taille;

    private Config(String apiUrl, String apiKey, Path repertoire, String urlPhp,
                   long intervalleSecondes, int taille) {
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.repertoire = repertoire;
        this.urlPhp = urlPhp;
        this.intervalleSecondes = intervalleSecondes;
        this.taille = taille;
    }

    public static Config charger(Path fichier) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        String apiUrl = obligatoire(properties, "api.url");
        validerUrl(apiUrl, "api.url");
        String apiKey = obligatoire(properties, "api.key");
        if ("CHANGEZ_MOI".equalsIgnoreCase(apiKey)) {
            throw new IllegalArgumentException("Remplacez la valeur exemple de api.key");
        }

        String urlPhp = obligatoire(properties, "url.php");
        if (!urlPhp.contains("{id}")) {
            throw new IllegalArgumentException("url.php doit contenir {id}");
        }
        validerUrl(urlPhp.replace("{id}", "1"), "url.php");

        int taille = entier(properties, "taille", 300);
        if (taille < 100 || taille > 2000) {
            throw new IllegalArgumentException("taille doit etre comprise entre 100 et 2000");
        }

        long intervalleSecondes = entierLong(properties, "intervalle.secondes", 30);
        if (intervalleSecondes < 0 || intervalleSecondes > Long.MAX_VALUE / 1000) {
            throw new IllegalArgumentException("intervalle.secondes est hors limites");
        }

        return new Config(apiUrl, apiKey, Path.of(obligatoire(properties, "repertoire")),
                urlPhp, intervalleSecondes, taille);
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
        long valeur = entierLong(properties, cle, defaut);
        if (valeur < Integer.MIN_VALUE || valeur > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(cle + " doit etre un entier valide");
        }
        return (int) valeur;
    }

    private static long entierLong(Properties properties, String cle, long defaut) {
        String valeur = properties.getProperty(cle);
        if (valeur == null || valeur.isBlank()) {
            return defaut;
        }
        try {
            return Long.parseLong(valeur.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(cle + " doit etre un entier : " + valeur, e);
        }
    }
}
