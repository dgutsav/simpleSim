package leaguesystem;

import java.util.List;

public class GoalDifferenceTiebreaker implements Tiebreaker {
    @Override
    public int compare(Team a, Team b, List<Match> matches) {
        return Integer.compare(b.getGoalDifference(), a.getGoalDifference());
    }
}
