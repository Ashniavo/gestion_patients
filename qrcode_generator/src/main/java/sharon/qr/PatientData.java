package sharon.qr;

/** Un patient tel que renvoye par l'API getAll. */
public class PatientData {

    private int id;
    private String nom;
    private String email;

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return "#" + id + " " + nom;
    }
}
