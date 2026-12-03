package sharon.app.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Acces aux proprietes de config.properties (cdn.baseUrl, api.key, ...). */
public final class AppConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties introuvable");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private AppConfig() {}

    public static String get(String cle, String defaut) {
        String v = PROPS.getProperty(cle);
        return (v == null || v.isBlank()) ? defaut : v.trim();
    }
}
