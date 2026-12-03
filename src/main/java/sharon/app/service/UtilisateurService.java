package sharon.app.service;

import java.util.Optional;

import sharon.app.dao.UtilisateurDao;
import sharon.app.models.Utilisateur;

public class UtilisateurService {

    private final UtilisateurDao dao = new UtilisateurDao();

    public Optional<Utilisateur> findByEmail(String email) {
        return dao.findByEmail(email);
    }

    /** Charge l'utilisateur depuis la base, sans son hash de mot de passe. */
    public Optional<Utilisateur> charger(String email) {
        Optional<Utilisateur> u = dao.findByEmail(email);
        u.ifPresent(x -> x.setMotDePasse(null));
        return u;
    }
}
