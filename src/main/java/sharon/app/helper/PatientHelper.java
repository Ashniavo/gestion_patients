package sharon.app.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import sharon.app.dto.PatientDto;
import sharon.app.models.Patient;
import sharon.app.models.Utilisateur;
import sharon.app.util.PasswordUtil;

public final class PatientHelper {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private PatientHelper() {}

    /** Validation du formulaire. Liste vide = formulaire valide. */
    public static List<String> valider(PatientDto dto, boolean creation) {
        List<String> erreurs = new ArrayList<>();

        String nom = dto.getNom();
        if (nom == null || nom.isBlank()) {
            erreurs.add("Le nom est obligatoire");
        } else if (nom.trim().length() > 100) {
            erreurs.add("Le nom ne doit pas depasser 100 caracteres");
        }

        String email = dto.getEmail();
        if (email == null || email.isBlank()) {
            erreurs.add("L'email est obligatoire");
        } else if (email.trim().length() > 150 || !EMAIL.matcher(email.trim()).matches()) {
            erreurs.add("L'email est invalide");
        }

        String mdp = dto.getMotDePasse();
        boolean mdpVide = (mdp == null || mdp.isEmpty());
        if (creation && mdpVide) {
            erreurs.add("Le mot de passe est obligatoire");
        } else if (!mdpVide && (mdp.length() < 6 || mdp.length() > 72)) {
            erreurs.add("Le mot de passe doit contenir entre 6 et 72 caracteres");
        }
        return erreurs;
    }

    /** Remplit un Utilisateur (role PATIENT) depuis le DTO. Le mot de passe est hache s'il est saisi. */
    public static Utilisateur remplir(Utilisateur u, PatientDto dto) {
        u.setNom(dto.getNom().trim());
        u.setEmail(dto.getEmail().trim());
        if (dto.getMotDePasse() != null && !dto.getMotDePasse().isEmpty()) {
            u.setMotDePasse(PasswordUtil.hash(dto.getMotDePasse()));
        }
        u.setRole("PATIENT");
        return u;
    }

    /** Pre-remplit le formulaire de modification (sans mot de passe). */
    public static PatientDto versDto(Patient p) {
        PatientDto dto = new PatientDto();
        dto.setId(p.getId());
        dto.setNom(p.getNom());
        dto.setEmail(p.getEmail());
        return dto;
    }
}
