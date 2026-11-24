package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class League {
    private final String id;
    private String name;
    private int tier;
    private List<Team> teams;
    private Format format;
    private List<Fixture> fixtures;
    private Standings standings;

    public League(String id, String name, int tier, Format format) {
        this(id, name, tier, new ArrayList<>(), format, new ArrayList<>(), new Standings());
    }

    public League(String id, String name, int tier, List<Team> teams, Format format, List<Fixture> fixtures, Standings standings) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.tier = tier;
        this.teams = teams == null ? new ArrayList<>() : new ArrayList<>(teams);
        this.format = format;
        this.fixtures = fixtures == null ? new ArrayList<>() : new ArrayList<>(fixtures);
        this.standings = standings == null ? new Standings() : standings;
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

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void setTeams(List<Team> teams) {
        this.teams = teams == null ? new ArrayList<>() : new ArrayList<>(teams);
    }

    public void addTeam(Team team) {
        if (!teams.contains(team)) {
            teams.add(team);
        }
    }

    public void removeTeam(Team team) {
        teams.remove(team);
    }

    public Format getFormat() {
        return format;
    }

    public void setFormat(Format format) {
        this.format = format;
    }

    public List<Fixture> getFixtures() {
        return fixtures;
    }

    public void setFixtures(List<Fixture> fixtures) {
        this.fixtures = fixtures == null ? new ArrayList<>() : new ArrayList<>(fixtures);
    }

    public Standings getStandings() {
        return standings;
    }

    public void setStandings(Standings standings) {
        this.standings = standings;
    }

    public List<Match> getAllMatches() {
        List<Match> matches = new ArrayList<>();
        for (Fixture f : fixtures) {
            matches.addAll(f.matches());
        }
        return matches;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        League league = (League) o;
        return Objects.equals(id, league.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "League{%s, tier=%d, teams=%d}".formatted(name, tier, teams.size());
    }
}
