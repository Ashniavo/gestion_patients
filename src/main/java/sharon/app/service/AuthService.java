package sharon.app.service;

import java.util.Optional;

import sharon.app.dao.UtilisateurDao;
import sharon.app.models.Utilisateur;
import sharon.app.util.PasswordUtil;

public class AuthService {

    private final UtilisateurDao dao = new UtilisateurDao();

    /** true seulement si l'email existe ET que le mot de passe correspond au hash. */
    public boolean auth(String email, String motDePasse) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            return false;
        }
        Optional<Utilisateur> u = dao.findByEmail(email.trim());   // check email
        if (u.isEmpty()) {
            return false;
        }
        return PasswordUtil.verify(motDePasse, u.get().getMotDePasse());   // check mdp
    }
}
