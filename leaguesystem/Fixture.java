package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record Fixture(int round, List<Match> matches) {
    public Fixture {
        matches = matches == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(matches));
    }
}
