package leaguesystem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RoundRobinFormat implements Format {
    private final boolean doubleRound;
    private final Standings standings;

    public RoundRobinFormat(boolean doubleRound) {
        this(doubleRound, new Standings());
    }

    public RoundRobinFormat(boolean doubleRound, Standings standings) {
        this.doubleRound = doubleRound;
        this.standings = standings == null ? new Standings() : standings;
    }

    public boolean isDoubleRound() {
        return doubleRound;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        if (teams == null || teams.size() < 2) {
            return List.of();
        }

        List<Team> list = new ArrayList<>(teams);
        boolean hasBye = (list.size() % 2 != 0);
        if (hasBye) {
            list.add(null);
        }

        int n = list.size();
        int rounds = n - 1;
        int matchesPerRound = n / 2;

        List<Fixture> fixtures = new ArrayList<>();

        for (int r = 0; r < rounds; r++) {
            List<Match> roundMatches = new ArrayList<>();
            for (int i = 0; i < matchesPerRound; i++) {
                Team t1 = list.get(i);
                Team t2 = list.get(n - 1 - i);

                if (t1 != null && t2 != null) {
                    // Alternate home/away venue to balance home matches
                    boolean homeFirst = (i == 0) ? (r % 2 == 0) : ((i + r) % 2 == 0);
                    Team home = homeFirst ? t1 : t2;
                    Team away = homeFirst ? t2 : t1;
                    roundMatches.add(new Match(home, away, r + 1, Stage.LEAGUE));
                }
            }
            fixtures.add(new Fixture(r + 1, roundMatches));

            // Circle method: keep index 0 fixed, rotate others clockwise
            Team last = list.remove(n - 1);
            list.add(1, last);
        }

        if (doubleRound) {
            int firstHalfRounds = fixtures.size();
            for (int r = 0; r < firstHalfRounds; r++) {
                Fixture f = fixtures.get(r);
                int mirroredRound = firstHalfRounds + r + 1;
                List<Match> mirroredMatches = new ArrayList<>();
                for (Match m : f.matches()) {
                    mirroredMatches.add(new Match(m.getAway(), m.getHome(), mirroredRound, Stage.LEAGUE));
                }
                fixtures.add(new Fixture(mirroredRound, mirroredMatches));
            }
        }

        return fixtures;
    }

    @Override
    public Outcome resolve(List<Match> matches) {
        Set<Team> teamSet = new LinkedHashSet<>();
        for (Match m : matches) {
            teamSet.add(m.getHome());
            teamSet.add(m.getAway());
        }
        List<Team> teams = new ArrayList<>(teamSet);
        List<Team> ranked = standings.sort(teams, matches);
        List<Team> qualifiers = ranked.isEmpty() ? List.of() : List.of(ranked.get(0));
        return new Outcome(ranked, qualifiers);
    }
}
