package leaguesystem;

import java.util.Objects;

public class Match {
    private final Team home;
    private final Team away;
    private int homeGoals;
    private int awayGoals;
    private int round;
    private Stage stage;
    private boolean played;

    public Match(Team home, Team away, int round, Stage stage) {
        this(home, away, 0, 0, round, stage, false);
    }

    public Match(Team home, Team away, int homeGoals, int awayGoals, int round, Stage stage, boolean played) {
        this.home = Objects.requireNonNull(home, "home team must not be null");
        this.away = Objects.requireNonNull(away, "away team must not be null");
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.round = round;
        this.stage = stage == null ? Stage.LEAGUE : stage;
        this.played = played;
    }

    public Team getHome() {
        return home;
    }

    public Team getAway() {
        return away;
    }

    public int getHomeGoals() {
        return homeGoals;
    }

    public void setHomeGoals(int homeGoals) {
        this.homeGoals = homeGoals;
    }

    public int getAwayGoals() {
        return awayGoals;
    }

    public void setAwayGoals(int awayGoals) {
        this.awayGoals = awayGoals;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public boolean isPlayed() {
        return played;
    }

    public void setPlayed(boolean played) {
        this.played = played;
    }

    public void setScore(int homeGoals, int awayGoals) {
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.played = true;
    }

    public boolean involves(Team team) {
        return home.equals(team) || away.equals(team);
    }

    public Team getOpponent(Team team) {
        if (home.equals(team)) return away;
        if (away.equals(team)) return home;
        throw new IllegalArgumentException("Team %s does not participate in match".formatted(team.getName()));
    }

    @Override
    public String toString() {
        if (played) {
            return "[R%d %s] %s %d - %d %s".formatted(round, stage, home.getName(), homeGoals, awayGoals, away.getName());
        }
        return "[R%d %s] %s vs %s".formatted(round, stage, home.getName(), away.getName());
    }
}
