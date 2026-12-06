package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public class InMemoryPersonRepository implements PersonStore {
    private final List<Person> people = List.of(
            new Person(3, "Carla", Instant.EPOCH),
            new Person(1, "Ada", Instant.ofEpochSecond(946684800)),
            new Person(2, "Bruno", Instant.ofEpochSecond(978307200))
    );

    @Override
    public List<Person> fromId(int minimumId) {
        return people.stream()
                .filter(person -> person.id() >= minimumId)
                .sorted(Comparator.comparingInt(Person::id))
                .toList();
    }
}
