package sharon.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import sharon.app.config.Db;
import sharon.app.models.Utilisateur;

public class UtilisateurDao {

    private static final String SELECT =
            "SELECT u.id, u.nom, u.email, u.mot_de_passe, r.nom AS role "
          + "FROM utilisateur u JOIN role r ON r.id = u.role_id ";

    public Optional<Utilisateur> findByEmail(String email) {
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE u.email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur findByEmail", e);
        }
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(rs.getString("role"));
        return u;
    }
}
