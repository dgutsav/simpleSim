package leaguesystem;

import java.util.List;

@FunctionalInterface
public interface Tiebreaker {
    int compare(Team a, Team b, List<Match> matches);
}
