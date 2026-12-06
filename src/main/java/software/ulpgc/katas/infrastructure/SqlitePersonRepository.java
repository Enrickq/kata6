package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.architecture.PersonStoreException;

import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SqlitePersonRepository implements PersonStore {
    private static final String QUERY = """
            SELECT id, name, birthday FROM people
            WHERE id >= ?
            ORDER BY id
            """;
    private final Path database;

    public SqlitePersonRepository(Path database) {
        this.database = database;
    }

    @Override
    public List<Person> fromId(int minimumId) {
        String url = "jdbc:sqlite:" + database.toUri().toASCIIString() + "?mode=ro";
        try (var connection = DriverManager.getConnection(url);
             var query = connection.prepareStatement(QUERY)) {
            query.setInt(1, minimumId);
            try (var rows = query.executeQuery()) {
                List<Person> people = new ArrayList<>();
                while (rows.next()) people.add(toPerson(rows));
                return List.copyOf(people);
            }
        } catch (SQLException e) {
            throw new PersonStoreException("No se pudo leer " + database.getFileName()
                    + ". Comprueba el archivo y la tabla people.", e);
        }
    }

    private Person toPerson(ResultSet row) throws SQLException {
        return new Person(row.getInt("id"), row.getString("name"),
                Instant.ofEpochSecond(row.getLong("birthday")));
    }
}
