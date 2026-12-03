package sharon.app.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class QrUrlUtil {

    private static final String CDN_BASE_URL;

    static {
        Properties properties = new Properties();
        try (InputStream input = QrUrlUtil.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties introuvable");
            }
            properties.load(input);
            CDN_BASE_URL = properties.getProperty("cdn.baseUrl", "").replaceAll("/+$", "");
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private QrUrlUtil() {}

    public static String buildPatientQrUrl(int patientId) {
        return CDN_BASE_URL + "/" + patientId + "/qrcode/" + patientId + "-qrcode.jpeg";
    }
}
