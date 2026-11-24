package leaguesystem;

import java.util.List;

public interface Format {
    List<Fixture> generateFixtures(List<Team> teams);
    Outcome resolve(List<Match> matches);
}
