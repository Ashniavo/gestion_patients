package sharon.app.controllers;

import java.util.Optional;

import sharon.app.models.Utilisateur;
import sharon.app.service.UtilisateurService;
import sharon.sprintmvc.annotation.Controller;
import sharon.sprintmvc.annotation.NeedLogin;
import sharon.sprintmvc.annotation.URLMapping;
import sharon.sprintmvc.utils.ModelAndView;
import sharon.sprintmvc.utils.MySession;

@Controller("HomeController")
public class HomeController {

    private final UtilisateurService utilisateurService = new UtilisateurService();

    @NeedLogin   // medecin ou patient
    @URLMapping(value = "/api/home", method = "GET")
    public ModelAndView home(MySession session) {
        ModelAndView mav = new ModelAndView();

        // email depuis la session
        Utilisateur enSession = (Utilisateur) session.getAttribute("isConnected");

        // charge l'utilisateur a chaque visite (donnees fraiches)
        Optional<Utilisateur> u = utilisateurService.charger(enSession.getEmail());

        if (u.isEmpty()) {   // compte supprime pendant que la session etait ouverte
            session.destroy();
            mav.setView("login");
            return mav;
        }

        mav.addValue("utilisateur", u.get());
        mav.setView("home");
        return mav;
    }
}
