package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Login state and salted PBKDF2 password hashing. */
public final class Auth {
    private static String user, role;
    private Auth() { }

    public static String user() { return user; }
    public static String role() { return role; }
    public static boolean isAdmin() { return "Admin".equals(role); }

    public static String hash(char[] password) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder b = Base64.getEncoder();
        return b.encodeToString(salt) + ":" + b.encodeToString(derive(password, salt));
    }

    private static byte[] derive(char[] password, byte[] salt) throws Exception {
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(password, salt, 120_000, 256)).getEncoded();
    }

    public static void createDefaultAdmin() throws Exception {
        if (Database.query("SELECT 1 FROM users").isEmpty())
            Database.update("INSERT INTO users(username,password_hash,role) VALUES(?,?,?)",
                    "admin", hash("admin123".toCharArray()), "Admin");
    }

    public static boolean login(String name, char[] password) throws Exception {
        ArrayList<Object[]> found = Database.query("SELECT username, password_hash, role FROM users WHERE username=?", name.trim());
        if (found.isEmpty()) return false;
        String[] parts = found.get(0)[1].toString().split(":");
        Base64.Decoder b = Base64.getDecoder();
        if (!MessageDigest.isEqual(b.decode(parts[1]), derive(password, b.decode(parts[0])))) return false;
        user = found.get(0)[0].toString();
        role = found.get(0)[2].toString();
        return true;
    }
}
