package sharon.app.controllers;

import java.util.List;
import java.util.Optional;

import sharon.app.dto.PatientDto;
import sharon.app.helper.PatientHelper;
import sharon.app.models.Patient;
import sharon.app.service.PatientService;
import sharon.app.util.CdnUtil;
import sharon.sprintmvc.annotation.Controller;
import sharon.sprintmvc.annotation.NeedLogin;
import sharon.sprintmvc.annotation.Param;
import sharon.sprintmvc.annotation.URLMapping;
import sharon.sprintmvc.utils.ModelAndView;

@Controller("PatientController")
public class PatientController {

    private final PatientService service = new PatientService();

    // ---------- Liste ----------
    @URLMapping(value = "/api/patients", method = "GET")
    @NeedLogin("MEDECIN")
    public ModelAndView listerPatient(@Param("msg") String msg) {
        ModelAndView mav = new ModelAndView();
        mav.addValue("patients", service.getAllPatients());
        String message = messageDe(msg);
        if (message != null) {
            mav.addValue("message", message);
        }
        mav.setView("patients/listePatient");
        return mav;
    }

    // ---------- Create ----------
    @URLMapping(value = "/api/patients/new", method = "GET")
    @NeedLogin("MEDECIN")
    public ModelAndView nouveau() {
        return formulaire(new PatientDto(), "save", "Ajouter un patient", null);
    }

    @URLMapping(value = "/api/patients/save", method = "POST")
    @NeedLogin("MEDECIN")
    public ModelAndView save(@Param("patient") PatientDto dto) {
        List<String> erreurs = service.creer(dto);
        if (!erreurs.isEmpty()) {
            return formulaire(dto, "save", "Ajouter un patient", erreurs);
        }
        return redirection("/api/patients?msg=cree");
    }

    // ---------- Update ----------
    @URLMapping(value = "/api/patients/edit", method = "GET")
    @NeedLogin("MEDECIN")
    public ModelAndView edit(@Param("id") int id) {
        Optional<Patient> p = service.findById(id);
        if (p.isEmpty()) {
            return redirection("/api/patients?msg=introuvable");
        }
        return formulaire(PatientHelper.versDto(p.get()), "update", "Modifier un patient", null);
    }

    @URLMapping(value = "/api/patients/update", method = "POST")
    @NeedLogin("MEDECIN")
    public ModelAndView update(@Param("patient") PatientDto dto) {
        List<String> erreurs = service.modifier(dto);
        if (!erreurs.isEmpty()) {
            return formulaire(dto, "update", "Modifier un patient", erreurs);
        }
        return redirection("/api/patients?msg=modifie");
    }

    // ---------- Delete ----------
    @URLMapping(value = "/api/patients/delete", method = "POST")
    @NeedLogin("MEDECIN")
    public ModelAndView delete(@Param("id") int id) {
        service.supprimer(id);
        return redirection("/api/patients?msg=supprime");
    }

    // ---------- Read ----------
    @URLMapping(value = "/api/patients/detail", method = "GET")
    @NeedLogin("MEDECIN")
    public ModelAndView detail(@Param("id") int id) {
        Optional<Patient> p = service.findById(id);
        if (p.isEmpty()) {
            return redirection("/api/patients?msg=introuvable");
        }
        ModelAndView mav = new ModelAndView();
        mav.addValue("patient", p.get());
        mav.addValue("qrCodeUrl", CdnUtil.qrCodeUrl(p.get().getId()));
        mav.setView("patients/detailPatient");
        return mav;
    }

    // ---------- Utilitaires ----------
    private ModelAndView formulaire(PatientDto dto, String action, String titre, List<String> erreurs) {
        ModelAndView mav = new ModelAndView();
        mav.addValue("patient", dto);
        mav.addValue("action", action);
        mav.addValue("titre", titre);
        if (erreurs != null) {
            mav.addValue("erreurs", erreurs);
        }
        mav.setView("patients/formPatient");
        return mav;
    }

    private ModelAndView redirection(String url) {
        if (url.contains("msg=cree")) {
            return listerPatient("cree");
        }
        if (url.contains("msg=modifie")) {
            return listerPatient("modifie");
        }
        if (url.contains("msg=supprime")) {
            return listerPatient("supprime");
        }
        return listerPatient("introuvable");
    }

    /** Le message affiche vient d'un code fixe : jamais du texte libre de l'URL. */
    private String messageDe(String code) {
        if ("cree".equals(code)) return "Patient cree";
        if ("modifie".equals(code)) return "Patient modifie";
        if ("supprime".equals(code)) return "Patient supprime";
        if ("introuvable".equals(code)) return "Patient introuvable";
        return null;
    }
}
