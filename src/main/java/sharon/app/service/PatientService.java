package sharon.app.service;

import java.util.List;
import java.util.Optional;

import sharon.app.dao.PatientDao;
import sharon.app.dto.PatientDto;
import sharon.app.helper.PatientHelper;
import sharon.app.models.Patient;
import sharon.app.models.Utilisateur;
import sharon.app.service.QrCodePublisher;

public class PatientService {

    private final PatientDao dao = new PatientDao();
    private final QrCodePublisher qrCodePublisher = new QrCodePublisher();

    public List<Patient> getAllPatients() {
        return dao.findAll();
    }

    public Optional<Patient> findById(int id) {
        return dao.findById(id);
    }

    /** Retourne la liste des erreurs ; vide = patient cree. */
    public List<String> creer(PatientDto dto) {
        List<String> erreurs = PatientHelper.valider(dto, true);
        if (erreurs.isEmpty() && dao.emailExiste(dto.getEmail().trim(), 0)) {
            erreurs.add("Cet email est deja utilise");
        }
        if (!erreurs.isEmpty()) {
            return erreurs;
        }
        int patientId = dao.insert(PatientHelper.remplir(new Utilisateur(), dto));
        qrCodePublisher.publier(patientId);
        return erreurs;
    }

    /** Retourne la liste des erreurs ; vide = patient modifie. */
    public List<String> modifier(PatientDto dto) {
        List<String> erreurs = PatientHelper.valider(dto, false);
        int id = (dto.getId() == null) ? 0 : dto.getId();

        Optional<Patient> existant = dao.findById(id);
        if (existant.isEmpty()) {
            erreurs.add("Patient introuvable");
            return erreurs;
        }
        if (erreurs.isEmpty()
                && dao.emailExiste(dto.getEmail().trim(), existant.get().getUtilisateurId())) {
            erreurs.add("Cet email est deja utilise");
        }
        if (!erreurs.isEmpty()) {
            return erreurs;
        }
        dao.update(id, PatientHelper.remplir(new Utilisateur(), dto));
        return erreurs;
    }

    public void supprimer(int id) {
        dao.delete(id);
    }
}
