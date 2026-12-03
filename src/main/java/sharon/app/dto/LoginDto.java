package sharon.app.dto;

/** Lie les champs du formulaire login.email et login.motDePasse. */
public class LoginDto {

    private String email;
    private String motDePasse;

    public LoginDto() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
