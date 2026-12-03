package sharon.app.controllers;

import sharon.app.dto.LoginDto;
import sharon.app.models.Utilisateur;
import sharon.app.service.AuthService;
import sharon.app.service.UtilisateurService;
import sharon.sprintmvc.annotation.Controller;
import sharon.sprintmvc.annotation.Param;
import sharon.sprintmvc.annotation.URLMapping;
import sharon.sprintmvc.utils.ModelAndView;
import sharon.sprintmvc.utils.MySession;

@Controller("AuthController")
public class AuthController {

    private final AuthService authService = new AuthService();
    private final UtilisateurService utilisateurService = new UtilisateurService();

    @URLMapping(value = "/api/login", method = "GET")
    public ModelAndView showLogin() {
        ModelAndView mav = new ModelAndView();
        mav.setView("login");
        return mav;
    }

    @URLMapping(value = "/api/login", method = "POST")
    public ModelAndView login(@Param("login") LoginDto dto, MySession session) {
        ModelAndView mav = new ModelAndView();

        if (!authService.auth(dto.getEmail(), dto.getMotDePasse())) {
            mav.setView("login");
            mav.addValue("error", "Email ou mot de passe incorrect");
            return mav;
        }

        Utilisateur u = utilisateurService.findByEmail(dto.getEmail().trim())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable apres auth"));
        u.setMotDePasse(null);                       // ne jamais garder le hash en session
        session.setAttribute("isConnected", u);      // lu par @NeedLogin (email + role dans l'objet)

        mav.addValue("utilisateur", u);
        mav.setView("home");
        return mav;
    }

    @URLMapping(value = "/api/logout", method = "GET")
    public ModelAndView logout(MySession session) {
        session.destroy();
        ModelAndView mav = new ModelAndView();
        mav.setView("login");
        return mav;
    }
}
