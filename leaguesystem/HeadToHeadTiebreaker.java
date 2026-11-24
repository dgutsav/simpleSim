package leaguesystem;

import java.util.List;

public class HeadToHeadTiebreaker implements Tiebreaker {
    @Override
    public int compare(Team a, Team b, List<Match> matches) {
        if (matches == null || matches.isEmpty()) {
            return 0;
        }

        int pointsA = 0;
        int pointsB = 0;
        int goalsA = 0;
        int goalsB = 0;
        int matchCount = 0;

        for (Match match : matches) {
            if (!match.isPlayed()) {
                continue;
            }
            if (match.getHome().equals(a) && match.getAway().equals(b)) {
                matchCount++;
                goalsA += match.getHomeGoals();
                goalsB += match.getAwayGoals();
                if (match.getHomeGoals() > match.getAwayGoals()) {
                    pointsA += 3;
                } else if (match.getHomeGoals() < match.getAwayGoals()) {
                    pointsB += 3;
                } else {
                    pointsA += 1;
                    pointsB += 1;
                }
            } else if (match.getHome().equals(b) && match.getAway().equals(a)) {
                matchCount++;
                goalsB += match.getHomeGoals();
                goalsA += match.getAwayGoals();
                if (match.getHomeGoals() > match.getAwayGoals()) {
                    pointsB += 3;
                } else if (match.getHomeGoals() < match.getAwayGoals()) {
                    pointsA += 3;
                } else {
                    pointsA += 1;
                    pointsB += 1;
                }
            }
        }

        if (matchCount == 0) {
            return 0;
        }

        // Higher points ranks higher (negative)
        if (pointsA != pointsB) {
            return pointsB - pointsA;
        }

        int gdA = goalsA - goalsB;
        int gdB = goalsB - goalsA;
        if (gdA != gdB) {
            return gdB - gdA;
        }

        if (goalsA != goalsB) {
            return goalsB - goalsA;
        }

        return 0;
    }
}
