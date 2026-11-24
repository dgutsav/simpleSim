package leaguesystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Region {
    private final String id;
    private String name;
    private List<Team> teams;
    private League league;

    public Region(String id, String name) {
        this(id, name, new ArrayList<>(), null);
    }

    public Region(String id, String name, List<Team> teams, League league) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.teams = teams == null ? new ArrayList<>() : new ArrayList<>(teams);
        this.league = league;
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

    public League getLeague() {
        return league;
    }

    public void setLeague(League league) {
        this.league = league;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Region region = (Region) o;
        return Objects.equals(id, region.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Region{%s, teams=%d}".formatted(name, teams.size());
    }
}
