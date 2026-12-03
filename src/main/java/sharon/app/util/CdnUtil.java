package sharon.app.util;

import sharon.app.config.AppConfig;

/** Construit les URL des fichiers servis par le CDN (VirtualHost Apache). */
public final class CdnUtil {

    private CdnUtil() {}

    /** {cdn.baseUrl}/patient/{id}/qrcode/{id}-qrcode.jpeg */
    public static String qrCodeUrl(int patientId) {
        String base = AppConfig.get("cdn.baseUrl", "http://localhost");
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/patient/" + patientId + "/qrcode/" + patientId + "-qrcode.jpeg";
    }
}
