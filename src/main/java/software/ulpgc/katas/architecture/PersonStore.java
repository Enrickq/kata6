package software.ulpgc.katas.architecture;

import java.util.List;

public interface PersonStore {
    /** People with id >= minimumId, ordered by id. */
    List<Person> fromId(int minimumId);
}
