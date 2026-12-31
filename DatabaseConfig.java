import java.io.Console; // reads a password without showing it
import java.io.IOException; // thrown when a file can't be read
import java.io.InputStream; // reads a file
import java.nio.file.Files; // works with files
import java.nio.file.Path; // the location of a file
import java.sql.Connection; // one open session with the database
import java.sql.DriverManager; // finds the right driver and connects
import java.sql.SQLException; // thrown when the database reports a problem
import java.util.Properties; // reads key=value files

public class DatabaseConfig { // knows WHERE the database is and HOW to connect
    private final String url; // for example jdbc:mysql://localhost:3306/billing
    private final String user; // for example billing_app

    private DatabaseConfig(String url, String user) { // private: use load() to create one
        this.url = url;
        this.user = user;
    }

    // "mysql" -> reads config/mysql.properties
    public static DatabaseConfig load(String name) throws IOException {
        Path file = Path.of("config", name + ".properties");
        if (!Files.exists(file)) {
            throw new IOException("No settings file: " + file);
        }

        Properties settings = new Properties();
        try (InputStream in = Files.newInputStream(file)) { // closes the file automatically
            settings.load(in);
        }

        String url = settings.getProperty("db.url");
        String user = settings.getProperty("db.user");
        if (url == null || user == null) {
            throw new IOException("db.url or db.user is missing in " + file);
        }
        return new DatabaseConfig(url, user);
    }

    public Connection connect() throws SQLException, IOException { // opens the connection
        return DriverManager.getConnection(url, user, readPassword());
    }

    private String readPassword() throws IOException {
        String password = System.getenv("BILLING_DB_PASSWORD"); // set in the terminal?
        if (password != null) {
            return password;
        }

        Console console = System.console(); // null when there is no real terminal
        if (console == null) {
            throw new IOException("Please run the app from a terminal: run mysql");
        }
        char[] typed = console.readPassword("Password for %s: ", user); // hidden while typing
        return typed == null ? "" : new String(typed);
    }
}
