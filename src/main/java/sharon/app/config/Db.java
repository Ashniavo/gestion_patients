package sharon.app.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/** Fabrique de connexions JDBC. Les parametres sont centralises dans config.properties. */
public final class Db {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        try {
            URL = requiredProperty("db.url");
            USER = requiredProperty("db.user");
            PASSWORD = requiredProperty("db.password");
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Db() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String requiredProperty(String key) {
        return Objects.requireNonNull(AppConfig.get(key, null),
                "Propriete manquante dans config.properties: " + key);
    }
}
