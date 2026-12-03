package sharon.app.qr;

import java.io.IOException;
import java.io.InputStream;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import javax.imageio.ImageIO;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;

public final class PatientQrGenerator {

    public static void main(String[] args) throws Exception {
        Properties properties = loadProperties();
        String getAllUrl = properties.getProperty("qr.apiGetAllUrl");
        String outputDirectory = properties.getProperty("qr.outputDirectory");
        String phpPatientUrl = properties.getProperty("qr.phpPatientUrl");
        long refetchSeconds = Long.parseLong(
                properties.getProperty("qr.refetchSeconds", "30"));

        if (getAllUrl == null || outputDirectory == null || phpPatientUrl == null) {
            throw new IllegalStateException("Configuration QR incomplete");
        }

        HttpClient client = HttpClient.newHttpClient();
        if (args.length > 0 && "--once".equals(args[0])) {
            generateMissingQrCodes(client, getAllUrl, outputDirectory, phpPatientUrl);
            return;
        }

        while (true) {
            try {
                generateMissingQrCodes(client, getAllUrl, outputDirectory, phpPatientUrl);
            } catch (Exception e) {
                System.err.println("Erreur lors de la synchronisation des QR: " + e.getMessage());
            }
            Thread.sleep(refetchSeconds * 1000L);
        }
    }

    private static void generateMissingQrCodes(
            HttpClient client,
            String getAllUrl,
            String outputDirectory,
            String phpPatientUrl) throws IOException, InterruptedException, WriterException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(getAllUrl))
                .GET()
                .header("Accept", "application/json")
                .build();
        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("API getAll retourne HTTP " + response.statusCode());
        }

        JsonArray patients = JsonParser.parseString(response.body()).getAsJsonArray();
        for (JsonElement element : patients) {
            int id = element.getAsJsonObject().get("id").getAsInt();
            Path directory = Paths.get(outputDirectory, String.valueOf(id), "qrcode");
            Path image = directory.resolve(id + "-qrcode.jpeg");
            String qrContent = phpPatientUrl.replace("{id}", String.valueOf(id));
            if (Files.exists(image) && qrAlreadyContains(image, qrContent)) {
                continue;
            }

            Files.createDirectories(directory);
            BitMatrix matrix = new QRCodeWriter().encode(
                    qrContent,
                    BarcodeFormat.QR_CODE,
                    400,
                    400);
            MatrixToImageWriter.writeToPath(matrix, "JPEG", image);
            System.out.println("QR genere: " + image);
        }
    }

    private static boolean qrAlreadyContains(Path image, String expectedContent) {
        try {
            BufferedImage bufferedImage = ImageIO.read(image.toFile());
            if (bufferedImage == null) {
                return false;
            }
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(
                    new BufferedImageLuminanceSource(bufferedImage)));
            return expectedContent.equals(new MultiFormatReader().decode(bitmap).getText());
        } catch (IOException | NotFoundException | RuntimeException e) {
            return false;
        }
    }

    private static Properties loadProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = PatientQrGenerator.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IOException("config.properties introuvable");
            }
            properties.load(input);
        }
        return properties;
    }
}
