package leaguesystem;

import java.util.Objects;

public class Team {
    private final String id;
    private String name;
    private String region;
    private int tier;

    private int points;
    private int played;
    private int won;
    private int drawn;
    private int lost;
    private int goalsFor;
    private int goalsAgainst;

    public Team(String id, String name, String region, int tier) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.region = region;
        this.tier = tier;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public void addPoints(int delta) {
        this.points += delta;
    }

    public int getPlayed() {
        return played;
    }

    public void setPlayed(int played) {
        this.played = played;
    }

    public int getWon() {
        return won;
    }

    public void setWon(int won) {
        this.won = won;
    }

    public int getDrawn() {
        return drawn;
    }

    public void setDrawn(int drawn) {
        this.drawn = drawn;
    }

    public int getLost() {
        return lost;
    }

    public void setLost(int lost) {
        this.lost = lost;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public void setGoalsFor(int goalsFor) {
        this.goalsFor = goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public void setGoalsAgainst(int goalsAgainst) {
        this.goalsAgainst = goalsAgainst;
    }

    public int getGoalDifference() {
        return goalsFor - goalsAgainst;
    }

    public void recordMatch(int scored, int conceded, int matchPoints) {
        this.played++;
        this.goalsFor += scored;
        this.goalsAgainst += conceded;
        this.points += matchPoints;
        if (scored > conceded) {
            this.won++;
        } else if (scored < conceded) {
            this.lost++;
        } else {
            this.drawn++;
        }
    }

    public void resetStats() {
        this.points = 0;
        this.played = 0;
        this.won = 0;
        this.drawn = 0;
        this.lost = 0;
        this.goalsFor = 0;
        this.goalsAgainst = 0;
    }

    public Team copy() {
        Team copy = new Team(this.id, this.name, this.region, this.tier);
        copy.points = this.points;
        copy.played = this.played;
        copy.won = this.won;
        copy.drawn = this.drawn;
        copy.lost = this.lost;
        copy.goalsFor = this.goalsFor;
        copy.goalsAgainst = this.goalsAgainst;
        return copy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Team team = (Team) o;
        return Objects.equals(id, team.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "%s (P:%d W:%d D:%d L:%d GF:%d GA:%d GD:%d PTS:%d)".formatted(
                name, played, won, drawn, lost, goalsFor, goalsAgainst, getGoalDifference(), points
        );
    }
}
