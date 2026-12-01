package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gere la connexion a MySQL (pattern Singleton).
 *
 * La configuration est lue dans cet ordre (le dernier gagne) :
 *   1. valeurs par defaut (localhost, root, mot de passe vide)
 *   2. fichier "db.properties" a la racine du projet (NON versionne sur GitHub)
 *   3. variables d'environnement DB_URL, DB_USER, DB_PASSWORD
 *
 * Voir "db.properties.example" pour creer ton propre fichier.
 */
public class DatabaseManager {
    private static final String FICHIER_CONFIG = "db.properties";

    private static DatabaseManager instance;

    private final String url;
    private final String user;
    private final String password;

    private DatabaseManager() {
        Properties p = new Properties();
        p.setProperty("db.url",
                "jdbc:mysql://localhost:3306/bibliotheque?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
        p.setProperty("db.user", "root");
        p.setProperty("db.password", "");

        try (FileInputStream in = new FileInputStream(FICHIER_CONFIG)) {
            p.load(in);
        } catch (IOException e) {
            // pas de fichier : on garde les valeurs par defaut
        }

        this.url = valeur("DB_URL", p.getProperty("db.url"));
        this.user = valeur("DB_USER", p.getProperty("db.user"));
        this.password = valeur("DB_PASSWORD", p.getProperty("db.password"));
    }

    private static String valeur(String variableEnv, String parDefaut) {
        String v = System.getenv(variableEnv);
        return (v != null && !v.isEmpty()) ? v : parDefaut;
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Petit test de connexion : lance cette classe pour verifier que tout marche. */
    public static void main(String[] args) {
        try (Connection c = getInstance().getConnection()) {
            System.out.println("Connecte a la base : " + c.getCatalog());
        } catch (SQLException e) {
            System.out.println("Echec de connexion : " + e.getMessage());
        }
    }
}
