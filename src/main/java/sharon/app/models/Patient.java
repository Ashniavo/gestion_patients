package sharon.app.models;

/** Un patient : sa fiche (id) et les infos de son compte utilisateur. */
public class Patient {

    private Integer id;
    private transient Integer utilisateurId;
    private String nom;
    private String email;

    public Patient() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Integer utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
