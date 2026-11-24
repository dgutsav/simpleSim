package leaguesystem;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Season {
    private final int year;
    private final Pyramid pyramid;
    private final MatchSimulator simulator;
    private final Map<League, Standings> standingsMap = new LinkedHashMap<>();
    private final Map<League, Outcome> outcomes = new LinkedHashMap<>();
    private final Map<Team, TeamSeasonRecord> teamRecords = new HashMap<>();
    private PromotionRelegationResult promotionRelegationResult;

    public Season(int year, Pyramid pyramid) {
        this(year, pyramid, new DefaultMatchSimulator());
    }

    public Season(int year, Pyramid pyramid, MatchSimulator simulator) {
        this.year = year;
        this.pyramid = Objects.requireNonNull(pyramid, "pyramid must not be null");
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
    }

    public int getYear() {
        return year;
    }

    public Pyramid getPyramid() {
        return pyramid;
    }

    public MatchSimulator getSimulator() {
        return simulator;
    }

    public Map<League, Standings> getStandingsMap() {
        return Collections.unmodifiableMap(standingsMap);
    }

    public Map<League, Outcome> getOutcomes() {
        return Collections.unmodifiableMap(outcomes);
    }

    public PromotionRelegationResult getPromotionRelegationResult() {
        return promotionRelegationResult;
    }

    public Map<Team, TeamSeasonRecord> getTeamRecords() {
        return Collections.unmodifiableMap(teamRecords);
    }

    public void run() {
        standingsMap.clear();
        outcomes.clear();
        teamRecords.clear();

        for (Tier tier : pyramid.getTiers()) {
            for (League league : tier.getLeagues()) {
                // Reset stats for fresh season
                for (Team t : league.getTeams()) {
                    t.resetStats();
                }

                Standings standings = league.getStandings();
                List<Fixture> fixtures = league.getFormat().generateFixtures(league.getTeams());
                league.setFixtures(fixtures);

                for (Fixture fixture : fixtures) {
                    for (Match match : fixture.matches()) {
                        simulator.simulate(match);
                        standings.update(match);
                    }
                }

                standingsMap.put(league, standings);
                List<Team> sorted = standings.sort(league.getTeams(), league.getAllMatches());
                Outcome outcome = league.getFormat().resolve(league.getAllMatches());
                outcomes.put(league, outcome);

                for (int rank = 1; rank <= sorted.size(); rank++) {
                    Team t = sorted.get(rank - 1);
                    teamRecords.put(t, new TeamSeasonRecord(
                            year,
                            tier.getLevel(),
                            league.getId(),
                            league.getName(),
                            rank,
                            t.getPoints(),
                            t.getWon(),
                            t.getDrawn(),
                            t.getLost(),
                            t.getGoalsFor(),
                            t.getGoalsAgainst(),
                            t.getGoalDifference()
                    ));
                }
            }
        }

        PromotionRelegation pr = new PromotionRelegation(true, simulator);
        promotionRelegationResult = pr.apply(pyramid, standingsMap);
    }
}
