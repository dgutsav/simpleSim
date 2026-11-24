package leaguesystem;

import java.util.HashMap;
import java.util.Map;

public class FixedMatchSimulator implements MatchSimulator {
    private final int defaultHomeGoals;
    private final int defaultAwayGoals;
    private final Map<String, int[]> customScores = new HashMap<>();

    public FixedMatchSimulator() {
        this(1, 0);
    }

    public FixedMatchSimulator(int defaultHomeGoals, int defaultAwayGoals) {
        this.defaultHomeGoals = defaultHomeGoals;
        this.defaultAwayGoals = defaultAwayGoals;
    }

    public FixedMatchSimulator setScore(Team home, Team away, int homeGoals, int awayGoals) {
        customScores.put(scoreKey(home.getId(), away.getId()), new int[]{homeGoals, awayGoals});
        return this;
    }

    public FixedMatchSimulator setScore(String homeId, String awayId, int homeGoals, int awayGoals) {
        customScores.put(scoreKey(homeId, awayId), new int[]{homeGoals, awayGoals});
        return this;
    }

    @Override
    public Match simulate(Match match) {
        String key = scoreKey(match.getHome().getId(), match.getAway().getId());
        if (customScores.containsKey(key)) {
            int[] score = customScores.get(key);
            match.setScore(score[0], score[1]);
        } else {
            match.setScore(defaultHomeGoals, defaultAwayGoals);
        }
        return match;
    }

    private String scoreKey(String homeId, String awayId) {
        return homeId + "->" + awayId;
    }
}
