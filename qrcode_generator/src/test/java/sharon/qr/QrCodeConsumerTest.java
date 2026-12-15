package sharon.qr;

import static org.junit.Assert.assertEquals;

import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class QrCodeConsumerTest {

    @Test
    public void litIdentifiantPatientDuMessage() {
        assertEquals(123, QrCodeConsumer.lirePatientId(
                "{\"patientId\":123}".getBytes(StandardCharsets.UTF_8)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void refuseUnIdentifiantPatientAbsent() {
        QrCodeConsumer.lirePatientId("{\"other\":123}".getBytes(StandardCharsets.UTF_8));
    }

    @Test(expected = IllegalArgumentException.class)
    public void refuseUnIdentifiantPatientNonPositif() {
        QrCodeConsumer.lirePatientId("{\"patientId\":0}".getBytes(StandardCharsets.UTF_8));
    }

    @Test(expected = IllegalArgumentException.class)
    public void refuseUnIdentifiantPatientNonEntier() {
        QrCodeConsumer.lirePatientId("{\"patientId\":1.5}".getBytes(StandardCharsets.UTF_8));
    }
}
