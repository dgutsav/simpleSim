package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Scoring {
    private final int winPoints;
    private final int drawPoints;
    private final int lossPoints;
    private final List<BonusRule> bonusRules;

    public Scoring() {
        this(3, 1, 0, List.of());
    }

    public Scoring(int winPoints, int drawPoints, int lossPoints) {
        this(winPoints, drawPoints, lossPoints, List.of());
    }

    public Scoring(int winPoints, int drawPoints, int lossPoints, List<BonusRule> bonusRules) {
        this.winPoints = winPoints;
        this.drawPoints = drawPoints;
        this.lossPoints = lossPoints;
        this.bonusRules = bonusRules == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(bonusRules));
    }

    public static Scoring standard() {
        return new Scoring(3, 1, 0, List.of());
    }

    public int getWinPoints() {
        return winPoints;
    }

    public int getDrawPoints() {
        return drawPoints;
    }

    public int getLossPoints() {
        return lossPoints;
    }

    public List<BonusRule> getBonusRules() {
        return bonusRules;
    }

    public int calculatePoints(Match match, Team team) {
        if (!match.isPlayed() || !match.involves(team)) {
            return 0;
        }
        boolean isHome = match.getHome().equals(team);
        int scored = isHome ? match.getHomeGoals() : match.getAwayGoals();
        int conceded = isHome ? match.getAwayGoals() : match.getHomeGoals();

        int points;
        if (scored > conceded) {
            points = winPoints;
        } else if (scored == conceded) {
            points = drawPoints;
        } else {
            points = lossPoints;
        }

        for (BonusRule rule : bonusRules) {
            points += rule.bonus(match, team);
        }
        return points;
    }
}
