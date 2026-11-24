package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record Outcome(List<Team> rankedTeams, List<Team> qualifiers) {
    public Outcome {
        rankedTeams = rankedTeams == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(rankedTeams));
        qualifiers = qualifiers == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(qualifiers));
    }
}
