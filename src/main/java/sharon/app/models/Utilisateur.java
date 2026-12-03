package sharon.app.models;

import java.io.Serializable;

import sharon.sprintmvc.utils.MySpringUser;

/** Utilisateur (medecin ou patient). Implemente MySpringUser pour que @NeedLogin lise son role. */
public class Utilisateur implements MySpringUser, Serializable {

    private Integer id;
    private String nom;
    private String email;
    private String motDePasse;   // hash BCrypt, mis a null avant de stocker en session
    private String role;         // "MEDECIN" ou "PATIENT"

    public Utilisateur() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    @Override
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() { return nom + " (" + role + ")"; }
}
