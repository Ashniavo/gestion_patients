package sharon.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sharon.app.config.Db;
import sharon.app.models.Patient;
import sharon.app.models.Utilisateur;

public class PatientDao {

    private static final String SELECT =
            "SELECT p.id, u.id AS utilisateur_id, u.nom, u.email "
          + "FROM patient p JOIN utilisateur u ON u.id = p.utilisateur_id ";

    public List<Patient> findAll() {
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY u.nom");
             ResultSet rs = ps.executeQuery()) {
            List<Patient> liste = new ArrayList<>();
            while (rs.next()) {
                liste.add(map(rs));
            }
            return liste;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur findAll patients", e);
        }
    }

    public Optional<Patient> findById(int id) {
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur findById patient", e);
        }
    }

    /** true si l'email est deja pris par un autre utilisateur que exceptUtilisateurId (0 = aucun). */
    public boolean emailExiste(String email, int exceptUtilisateurId) {
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM utilisateur WHERE email = ? AND id <> ?")) {
            ps.setString(1, email);
            ps.setInt(2, exceptUtilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur emailExiste", e);
        }
    }

    /** Cree le compte utilisateur (role du compte) ET la fiche patient, dans une transaction. */
    public int insert(Utilisateur u) {
        String sqlUser = "INSERT INTO utilisateur (nom, email, mot_de_passe, role_id) "
                       + "VALUES (?, ?, ?, (SELECT id FROM role WHERE nom = ?))";
        String sqlPatient = "INSERT INTO patient (utilisateur_id) VALUES (?)";
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement psU = c.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psP = c.prepareStatement(sqlPatient, Statement.RETURN_GENERATED_KEYS)) {
                psU.setString(1, u.getNom());
                psU.setString(2, u.getEmail());
                psU.setString(3, u.getMotDePasse());
                psU.setString(4, u.getRole());
                psU.executeUpdate();
                try (ResultSet keys = psU.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Aucun id genere pour l'utilisateur");
                    }
                    psP.setInt(1, keys.getInt(1));
                }
                psP.executeUpdate();
                int patientId;
                try (ResultSet keys = psP.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Aucun id genere pour le patient");
                    }
                    patientId = keys.getInt(1);
                }
                c.commit();
                return patientId;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur insert patient", e);
        }
    }

    /** Met a jour nom et email ; le mot de passe seulement s'il est renseigne dans u (deja hache). */
    public void update(int patientId, Utilisateur u) {
        boolean avecMdp = (u.getMotDePasse() != null);
        String sql = "UPDATE utilisateur SET nom = ?, email = ?"
                   + (avecMdp ? ", mot_de_passe = ?" : "")
                   + " WHERE id = (SELECT utilisateur_id FROM patient WHERE id = ?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, u.getNom());
            ps.setString(i++, u.getEmail());
            if (avecMdp) {
                ps.setString(i++, u.getMotDePasse());
            }
            ps.setInt(i, patientId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur update patient", e);
        }
    }

    /** Supprime le compte utilisateur lie ; la fiche patient part en cascade (ON DELETE CASCADE). */
    public void delete(int patientId) {
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement psSel = c.prepareStatement(
                         "SELECT utilisateur_id FROM patient WHERE id = ?");
                 PreparedStatement psDel = c.prepareStatement(
                         "DELETE FROM utilisateur WHERE id = ?")) {
                psSel.setInt(1, patientId);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        return;   // deja supprime
                    }
                    psDel.setInt(1, rs.getInt(1));
                }
                psDel.executeUpdate();
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur delete patient", e);
        }
    }

    private Patient map(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setUtilisateurId(rs.getInt("utilisateur_id"));
        p.setNom(rs.getString("nom"));
        p.setEmail(rs.getString("email"));
        return p;
    }
}
