package software.ulpgc.katas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.architecture.PeopleReport;
import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStoreException;
import software.ulpgc.katas.infrastructure.DatabaseSetup;
import software.ulpgc.katas.infrastructure.InMemoryPersonRepository;
import software.ulpgc.katas.infrastructure.SqlitePersonRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PeopleTest {
    @TempDir Path temp;
    private Path db;
    private SqlitePersonRepository sqlite;

    @BeforeEach
    void prepare() {
        db = temp.resolve("personas de prueba.db");
        DatabaseSetup.initialize(db);
        sqlite = new SqlitePersonRepository(db);
    }

    @Test
    void readsNamedColumnsAndConvertsEpochSeconds() {
        assertEquals(new Person(1, "Ada", Instant.parse("2000-01-01T00:00:00Z")), sqlite.fromId(1).getFirst());
    }

    @Test
    void bothAdaptersProduceTheSameOrderedReport() {
        var database = new PeopleReport(sqlite);
        var memory = new PeopleReport(new InMemoryPersonRepository());
        for (int id : List.of(1, 2, 3, 99)) assertEquals(memory.lines(id), database.lines(id));
        assertEquals(List.of(1, 2, 3), sqlite.fromId(1).stream().map(Person::id).toList());
    }

    @Test
    void includesTheMinimumId() {
        assertEquals(List.of(2, 3), sqlite.fromId(2).stream().map(Person::id).toList());
    }

    @Test
    void validQueryWithoutRowsProducesZero() {
        assertEquals(List.of("Total: 0"), new PeopleReport(sqlite).lines(99));
    }

    @Test
    void initializingTwicePreservesTheRows() {
        DatabaseSetup.initialize(db);
        assertEquals(3, sqlite.fromId(1).size());
    }

    @Test
    void renamedDatabaseFailsWithoutRecreatingTheOriginal() throws Exception {
        sqlite.fromId(1);
        Path backup = temp.resolve("copia.db");
        Files.move(db, backup);
        try {
            var failure = assertThrows(PersonStoreException.class, () -> sqlite.fromId(1));
            assertInstanceOf(SQLException.class, failure.getCause());
            assertFalse(Files.exists(db));
        } finally {
            Files.move(backup, db);
        }
        assertEquals(3, sqlite.fromId(1).size());
    }

    @Test
    void missingTableIsReported() throws Exception {
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + db.toUri());
             var statement = connection.createStatement()) {
            statement.execute("DROP TABLE people");
        }
        assertThrows(PersonStoreException.class, () -> sqlite.fromId(1));
    }

    @Test
    void cliShowsRowsAndTotal() {
        var buffer = new ByteArrayOutputStream();
        try (var out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            assertEquals(0, Main.run(new String[]{"sqlite", "2", db.toString()}, out, System.err));
        }
        var lines = buffer.toString(StandardCharsets.UTF_8).lines().toList();
        assertTrue(lines.getFirst().startsWith("2 | Bruno | 2001-01-01"));
        assertEquals("Total: 2", lines.getLast());
    }

    @Test
    void cliDistinguishesReadErrorsFromInvalidArguments() {
        var buffer = new ByteArrayOutputStream();
        try (var err = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            var missing = temp.resolve("ausente.db");
            assertEquals(1, Main.run(new String[]{"sqlite", "1", missing.toString()}, System.out, err));
            assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("No se pudo leer ausente.db"));
            assertEquals(2, Main.run(new String[]{"memoria", "abc"}, System.out, err));
            assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("entero"));
        }
    }
}
