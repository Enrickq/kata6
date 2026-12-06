package software.ulpgc.katas.architecture;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class PeopleReport {
    private final PersonStore store;

    public PeopleReport(PersonStore store) {
        this.store = store;
    }

    public List<String> lines(int minimumId) {
        var people = store.fromId(minimumId);
        List<String> lines = new ArrayList<>();
        for (Person person : people) {
            var date = person.birthday().atZone(ZoneOffset.UTC).toLocalDate();
            lines.add("%d | %s | %s".formatted(person.id(), person.name(), date));
        }
        lines.add("Total: " + people.size());
        return List.copyOf(lines);
    }
}
