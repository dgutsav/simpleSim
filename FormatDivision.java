import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import leaguesystem.Format;
import leaguesystem.Fixture;
import leaguesystem.Outcome;
import leaguesystem.Standings;
import leaguesystem.Team;
import leaguesystem.RoundRobinFormat;
import leaguesystem.DefaultMatchSimulator;

public class FormatDivision implements Division {
    private String name;
    private int comp_level;
    private int promotion_places;
    private int relegation_places;
    private String id;
    private List<CompetitionHistory> competitionHistory;
    private int nation_id;
    private int reputation;

    private List<String> teams;
    private Format format;
    private Standings standings;
    private Map<String, Team> teamMap;
    private List<Fixture> fixtures;
    private Outcome outcome;

    public FormatDivision(String name, int level, int promotion, int relegation, int rating, int nation_id, Format format) {
        this.name = name;
        this.comp_level = level;
        this.promotion_places = promotion;
        this.relegation_places = relegation;
        this.reputation = (rating + 10) * 2;
        this.nation_id = nation_id;
        this.format = format != null ? format : new RoundRobinFormat(true);
        this.standings = new Standings();
        this.competitionHistory = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.teamMap = new HashMap<>();
        this.fixtures = new ArrayList<>();
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public int getLevel() {
        return this.comp_level;
    }

    public int getPromotionPlaces() {
        return this.promotion_places;
    }

    public int getRelegationPlaces() {
        return this.relegation_places;
    }

    public int getNation() {
        return this.nation_id;
    }

    public int getReputation() {
        return this.reputation;
    }

    public Format getFormat() {
        return this.format;
    }

    public void setFormat(Format format) {
        this.format = format;
    }

    public Standings getStandings() {
        return this.standings;
    }

    public void setStandings(Standings standings) {
        this.standings = standings;
    }

    public void setTeams(List<String> teams) {
        this.teams = new ArrayList<>(teams);
        teamMap.clear();
        for (String cId : this.teams) {
            Club_Team club = Sim.getClub(cId);
            String teamName = club != null ? club.getName() : cId;
            teamMap.put(cId, new Team(cId, teamName, String.valueOf(nation_id), comp_level));
        }
    }

    public List<String> getTeams() {
        return this.teams;
    }

    public boolean isTeamInLeague(String team_id) {
        return this.teams != null && this.teams.contains(team_id);
    }

    public void startSeason() {
        for (Team t : teamMap.values()) {
            t.resetStats();
        }
        List<Team> teamList = new ArrayList<>(teamMap.values());
        this.fixtures = format.generateFixtures(teamList);
    }

    public void simulate() {
        List<leaguesystem.Match> allMatches = new ArrayList<>();

        for (Fixture f : fixtures) {
            for (leaguesystem.Match m : f.matches()) {
                Club_Team homeClub = Sim.getClub(m.getHome().getId());
                Club_Team awayClub = Sim.getClub(m.getAway().getId());

                if (homeClub != null && awayClub != null) {
                    Squad homeSquad = homeClub.getSeniorSquad();
                    Squad awaySquad = awayClub.getSeniorSquad();

                    Match simMatch = new Match();
                    simMatch.home_id = homeClub.getId();
                    simMatch.away_id = awayClub.getId();
                    simMatch.home_team = homeClub.getName();
                    simMatch.away_team = awayClub.getName();
                    MatchSimulator.simulateMatch(simMatch, homeSquad, awaySquad);

                    m.setScore(MatchSimulator.getHomeGoals(), MatchSimulator.getAwayGoals());
                } else {
                    new DefaultMatchSimulator().simulate(m);
                }

                standings.update(m);
                allMatches.add(m);
            }
        }

        this.outcome = format.resolve(allMatches);

        if (!Sim.TEST) {
            System.out.println("\n" + Sim.getSeasonNumber() + " " + name + " (" + format.getClass().getSimpleName() + ")");
            List<Team> ranked = outcome.rankedTeams();
            System.out.println("Pos  Team                     P   W   D   L   GF  GA  GD  PTS");
            System.out.println("---------------------------------------------------------");
            for (int i = 0; i < ranked.size(); i++) {
                Team t = ranked.get(i);
                System.out.printf("%-4d %-24s %2d  %2d  %2d  %2d  %3d %3d %4d  %3d%n",
                        (i + 1), t.getName(), t.getPlayed(), t.getWon(), t.getDrawn(), t.getLost(),
                        t.getGoalsFor(), t.getGoalsAgainst(), t.getGoalDifference(), t.getPoints());
            }
        }
    }

    public int getRankOfTeam(String team_id) {
        if (outcome == null) return -1;
        List<Team> ranked = outcome.rankedTeams();
        for (int i = 0; i < ranked.size(); i++) {
            if (ranked.get(i).getId().equals(team_id)) {
                return i + 1;
            }
        }
        return -1;
    }

    public String getTeamAtRank(int rank) {
        if (outcome == null || rank < 1 || rank > outcome.rankedTeams().size()) {
            return null;
        }
        return outcome.rankedTeams().get(rank - 1).getId();
    }

    public List<String> getPromotedTeams() {
        List<String> promoted = new ArrayList<>();
        if (outcome == null) return promoted;
        for (int i = 1; i <= this.promotion_places && i <= outcome.rankedTeams().size(); i++) {
            promoted.add(getTeamAtRank(i));
        }
        return promoted;
    }

    public List<String> getRelegatedTeams() {
        List<String> demoted = new ArrayList<>();
        if (outcome == null) return demoted;
        int size = outcome.rankedTeams().size();
        for (int i = size; i > size - this.relegation_places && i > 0; i--) {
            demoted.add(getTeamAtRank(i));
        }
        return demoted;
    }

    public void saveCompetitionHistory() {
        List<TeamHistory> histories = new ArrayList<>();
        for (int i = 1; i <= this.getTeams().size(); i++) {
            String teamId = getTeamAtRank(i);
            if (teamId == null) continue;
            Club_Team club = Sim.getClub(teamId);
            int rating = club != null ? (int) club.getBestSquadRating() : 0;
            TeamHistory history = new TeamHistory(teamId, i, rating);
            histories.add(history);
        }
        CompetitionHistory compHistory = new CompetitionHistory(Sim.getSeasonNumber(), histories);
        this.competitionHistory.add(compHistory);
    }

    public void showCompetitionHistory() {
        System.out.println(this.getName());
        for (CompetitionHistory compHistory : this.competitionHistory) {
            compHistory.show(3, false);
        }
    }

    public void updateTeamReputations() {
        if (this.getTeams().isEmpty()) return;
        int reputation_steps = (this.reputation / this.getTeams().size()) * 10;
        List<String> sorted_teams = CommonFunctions.sortByReputation(this.getTeams());
        for (int i = 0; i < this.getTeams().size(); i++) {
            String team = sorted_teams.get(i);
            int rank = getRankOfTeam(team);
            int diff = rank - (i + 1);
            if (diff > -3 && diff < 3) {
                continue;
            } else if (diff > 0) {
                Club_Team club = Sim.getClub(team);
                if (club != null) club.addReputation(reputation_steps * (diff - 3) * -1);
            } else {
                Club_Team club = Sim.getClub(team);
                if (club != null) club.addReputation(reputation_steps * ((diff * -1) + 3));
            }
        }
    }

    public void distributePrizeMoney() {
        if (this.getTeams().isEmpty()) return;
        long prize_money = this.reputation * 50000L * (long) (Math.pow(1.04, (this.reputation - 200)));
        int size = this.getTeams().size();
        float[] shares = new float[size];
        for (int i = 0; i < size / 2; i++) {
            float multiplier = ((size / 2) - i) * 0.05f;
            shares[i] = 1 + multiplier;
            shares[size - i - 1] = 1 - multiplier;
        }
        for (int i = 1; i <= size; i++) {
            double change = (double) prize_money * shares[i - 1];
            String teamId = getTeamAtRank(i);
            if (teamId != null) {
                Club_Team club = Sim.getClub(teamId);
                if (club != null) club.updateBudget((long) change);
            }
        }
    }

    public void endSeason() {
        saveCompetitionHistory();
        updateTeamReputations();
        distributePrizeMoney();
    }
}
