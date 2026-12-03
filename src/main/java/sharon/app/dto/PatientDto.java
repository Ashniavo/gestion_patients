package sharon.app.dto;

/** Lie les champs du formulaire patient.id, patient.nom, patient.email, patient.motDePasse. */
public class PatientDto {

    private Integer id;          // 0 si absent (creation)
    private String nom;
    private String email;
    private String motDePasse;   // obligatoire a la creation, optionnel a la modification

    public PatientDto() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
