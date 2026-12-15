package sharon.qr;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Map;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public final class QrCodeService {

    private final Path repertoire;
    private final int taille;

    public QrCodeService(Path repertoire, int taille) {
        this.repertoire = repertoire;
        this.taille = taille;
    }

    public Path cheminQrCode(int id) {
        verifierId(id);
        return repertoire.resolve("patient").resolve(String.valueOf(id))
                .resolve("qrcode").resolve(id + "-qrcode.jpeg");
    }

    public boolean existe(int id) throws IOException {
        Path fichier = cheminQrCode(id);
        return Files.isRegularFile(fichier) && Files.size(fichier) > 0;
    }

    public Path generer(int id, String contenu) throws WriterException, IOException {
        verifierId(id);
        if (contenu == null || contenu.isBlank()) {
            throw new IllegalArgumentException("Le contenu du QR code est obligatoire");
        }

        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix matrix = new QRCodeWriter().encode(
                contenu, BarcodeFormat.QR_CODE, taille, taille, hints);
        BufferedImage image = new BufferedImage(
                matrix.getWidth(), matrix.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < matrix.getHeight(); y++) {
            for (int x = 0; x < matrix.getWidth(); x++) {
                image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }

        Path target = cheminQrCode(id);
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), id + "-qrcode-", ".tmp");
        try {
            ecrireJpeg(image, temporary);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        if (!target.toFile().setReadable(true, false)) {
            throw new IOException("Impossible de rendre le QR code lisible par le serveur web");
        }
        return target;
    }

    private static void verifierId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant patient doit etre positif");
        }
    }

    private static void ecrireJpeg(BufferedImage image, Path fichier) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        try (ImageOutputStream output = ImageIO.createImageOutputStream(fichier.toFile())) {
            if (output == null) {
                throw new IOException("Impossible d'ouvrir le fichier temporaire du QR code");
            }
            ImageWriteParam parameters = writer.getDefaultWriteParam();
            parameters.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            parameters.setCompressionQuality(0.95f);
            writer.setOutput(output);
            writer.write(null, new IIOImage(image, null, null), parameters);
        } finally {
            writer.dispose();
        }
    }
}
