package sharon.app.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private PasswordUtil() {}

    public static String hash(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt());
    }

    public static boolean verify(String motDePasse, String hash) {
        if (motDePasse == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(motDePasse, hash);
        } catch (IllegalArgumentException e) {   // hash invalide en base
            return false;
        }
    }

    /** Usage : java -cp "target/classes:target/libs/*" sharon.app.util.PasswordUtil monMotDePasse */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage : PasswordUtil <motDePasse>");
            return;
        }
        System.out.println(hash(args[0]));
    }
}
