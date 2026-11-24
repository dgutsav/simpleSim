package leaguesystem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FinalGroupFormat implements Format {
    private final int qualifiers;
    private final RoundRobinFormat roundRobin;
    private final Standings standings;

    public FinalGroupFormat(int qualifiers) {
        this(qualifiers, false, new Standings());
    }

    public FinalGroupFormat(int qualifiers, boolean doubleRound, Standings standings) {
        this.qualifiers = qualifiers;
        this.standings = standings == null ? new Standings() : standings;
        this.roundRobin = new RoundRobinFormat(doubleRound, this.standings);
    }

    public int getQualifiers() {
        return qualifiers;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        if (teams == null || teams.isEmpty()) {
            return List.of();
        }
        int count = Math.min(qualifiers, teams.size());
        List<Team> finalGroupTeams = teams.subList(0, count);
        return roundRobin.generateFixtures(finalGroupTeams);
    }

    @Override
    public Outcome resolve(List<Match> matches) {
        Set<Team> teamSet = new LinkedHashSet<>();
        for (Match m : matches) {
            teamSet.add(m.getHome());
            teamSet.add(m.getAway());
        }
        List<Team> ranked = standings.sort(new ArrayList<>(teamSet), matches);
        List<Team> q = ranked.isEmpty() ? List.of() : List.of(ranked.get(0));
        return new Outcome(ranked, q);
    }
}
