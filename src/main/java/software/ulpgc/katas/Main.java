package software.ulpgc.katas;

import software.ulpgc.katas.architecture.PeopleReport;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.architecture.PersonStoreException;
import software.ulpgc.katas.infrastructure.DatabaseSetup;
import software.ulpgc.katas.infrastructure.InMemoryPersonRepository;
import software.ulpgc.katas.infrastructure.SqlitePersonRepository;

import java.io.PrintStream;
import java.nio.file.Path;

public class Main {
    private static final Path DEFAULT_DATABASE = Path.of("people.db");
    private static final String USAGE = "Uso: init [archivo] | sqlite [id-minimo [archivo]] | memoria [id-minimo]";

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            if (args.length == 0) throw new IllegalArgumentException(USAGE);
            if (args[0].equals("init")) {
                if (args.length > 2) throw new IllegalArgumentException(USAGE);
                Path database = args.length == 2 ? Path.of(args[1]) : DEFAULT_DATABASE;
                DatabaseSetup.initialize(database);
                out.println("Base preparada: " + database.getFileName());
                return 0;
            }
            PersonStore store = switch (args[0]) {
                case "sqlite" -> {
                    if (args.length > 3) throw new IllegalArgumentException(USAGE);
                    yield new SqlitePersonRepository(args.length == 3 ? Path.of(args[2]) : DEFAULT_DATABASE);
                }
                case "memoria" -> {
                    if (args.length > 2) throw new IllegalArgumentException(USAGE);
                    yield new InMemoryPersonRepository();
                }
                default -> throw new IllegalArgumentException(USAGE);
            };
            int minimumId = args.length >= 2 ? minimumId(args[1]) : 1;
            new PeopleReport(store).lines(minimumId).forEach(out::println);
            return 0;
        } catch (PersonStoreException e) {
            err.println(e.getMessage());
            return 1;
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            return 2;
        }
    }

    private static int minimumId(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El id mínimo debe ser un entero.", e);
        }
    }
}
