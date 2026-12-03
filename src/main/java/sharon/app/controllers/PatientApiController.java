package sharon.app.controllers;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import sharon.app.config.AppConfig;
import sharon.app.models.Patient;
import sharon.app.service.PatientService;
import sharon.sprintmvc.annotation.Controller;
import sharon.sprintmvc.annotation.Param;
import sharon.sprintmvc.annotation.RestApi;
import sharon.sprintmvc.annotation.URLMapping;

/**
 * API JSON pour les programmes externes (programme autonome des QR codes, page PHP).
 * Pas de @NeedLogin (pas de session) : protegee par la cle api.key de config.properties.
 */
@Controller("PatientApiController")
@RestApi
public class PatientApiController {

    private final PatientService service = new PatientService();

    /** GET /api/rest/patients?key=... -> tableau JSON [{id, nom, email}, ...] */
    @URLMapping(value = "/api/rest/patients", method = "GET")
    public List<Patient> getAll(@Param("key") String key) {
        verifierCle(key);
        return service.getAllPatients();
    }

    /** GET /api/rest/patients/find?id=1&key=... -> objet JSON {id, nom, email} */
    @URLMapping(value = "/api/rest/patients/find", method = "GET")
    public Patient findById(@Param("key") String key, @Param("id") int id) {
        verifierCle(key);
        return service.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient introuvable : " + id));
    }

    /** Refuse tout si api.key est vide ou si la cle recue est differente. */
    private void verifierCle(String recue) {
        String attendue = AppConfig.get("api.key", "");
        byte[] a = attendue.getBytes(StandardCharsets.UTF_8);
        byte[] r = (recue == null ? "" : recue).getBytes(StandardCharsets.UTF_8);
        if (a.length == 0 || !MessageDigest.isEqual(a, r)) {
            throw new SecurityException("Cle API invalide");
        }
    }
}
