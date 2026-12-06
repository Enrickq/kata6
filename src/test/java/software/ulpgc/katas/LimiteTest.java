package software.ulpgc.katas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.architecture.PeopleReport;
import software.ulpgc.katas.infrastructure.DatabaseSetup;
import software.ulpgc.katas.infrastructure.SqlitePersonRepository;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LimiteTest {
    @Test
    void maximumIntegerProducesAnEmptyReport(@TempDir Path temp) {
        Path db = temp.resolve("limite.db");
        DatabaseSetup.initialize(db);
        var report = new PeopleReport(new SqlitePersonRepository(db));
        assertEquals(List.of("Total: 0"), report.lines(Integer.MAX_VALUE));
    }
}
