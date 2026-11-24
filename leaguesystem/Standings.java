package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Standings {
    private final List<Tiebreaker> tiebreakers;
    private final Scoring scoring;

    public Standings() {
        this(List.of(new GoalDifferenceTiebreaker(), new GoalsScoredTiebreaker()), Scoring.standard());
    }

    public Standings(List<Tiebreaker> tiebreakers, Scoring scoring) {
        this.tiebreakers = tiebreakers == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(tiebreakers));
        this.scoring = scoring == null ? Scoring.standard() : scoring;
    }

    public List<Tiebreaker> getTiebreakers() {
        return tiebreakers;
    }

    public Scoring getScoring() {
        return scoring;
    }

    public void update(Match match) {
        if (!match.isPlayed()) {
            return;
        }
        Team home = match.getHome();
        Team away = match.getAway();

        int homePoints = scoring.calculatePoints(match, home);
        int awayPoints = scoring.calculatePoints(match, away);

        home.recordMatch(match.getHomeGoals(), match.getAwayGoals(), homePoints);
        away.recordMatch(match.getAwayGoals(), match.getHomeGoals(), awayPoints);
    }

    public List<Team> sort(List<Team> teams, List<Match> matches) {
        List<Team> sorted = new ArrayList<>(teams);
        sorted.sort((a, b) -> {
            if (a.getPoints() != b.getPoints()) {
                return Integer.compare(b.getPoints(), a.getPoints());
            }
            for (Tiebreaker tb : tiebreakers) {
                int cmp = tb.compare(a, b, matches);
                if (cmp != 0) {
                    return cmp;
                }
            }
            return a.getName().compareTo(b.getName());
        });
        return sorted;
    }
}
