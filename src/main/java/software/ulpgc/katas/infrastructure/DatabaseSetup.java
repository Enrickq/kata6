package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.PersonStoreException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseSetup {
    public static void initialize(Path database) {
        String schema = readScript("schema.sql");
        String seed = readScript("people.sql");
        String url = "jdbc:sqlite:" + database.toUri().toASCIIString() + "?mode=rwc";
        try (var connection = DriverManager.getConnection(url)) {
            connection.setAutoCommit(false);
            try (var statement = connection.createStatement()) {
                statement.executeUpdate(schema);
                statement.executeUpdate(seed);
                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new PersonStoreException("No se pudo preparar " + database.getFileName() + ".", e);
        }
    }

    private static String readScript(String name) {
        try (var input = DatabaseSetup.class.getResourceAsStream("/db/" + name)) {
            if (input == null) throw new IOException("Recurso SQL ausente");
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersonStoreException("No se pudo leer el recurso " + name + ".", e);
        }
    }
}
