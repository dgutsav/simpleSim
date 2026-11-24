package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RegionalFormat implements Format {
    private final List<Region> regions;
    private final Format nationalFormat;
    private final Standings standings;
    private final MatchSimulator simulator;

    public RegionalFormat(List<Region> regions, Format nationalFormat) {
        this(regions, nationalFormat, new Standings(), new DefaultMatchSimulator());
    }

    public RegionalFormat(List<Region> regions, Format nationalFormat, Standings standings, MatchSimulator simulator) {
        this.regions = regions == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(regions));
        this.nationalFormat = Objects.requireNonNull(nationalFormat, "nationalFormat must not be null");
        this.standings = standings == null ? new Standings() : standings;
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
    }

    public List<Region> getRegions() {
        return regions;
    }

    public Format getNationalFormat() {
        return nationalFormat;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        Map<Integer, List<Match>> roundMap = new LinkedHashMap<>();
        RoundRobinFormat rr = new RoundRobinFormat(false, standings);

        for (Region region : regions) {
            List<Team> regionTeams = region.getTeams();
            if (regionTeams == null || regionTeams.size() < 2) continue;

            List<Fixture> fixtures = rr.generateFixtures(regionTeams);
            for (Fixture f : fixtures) {
                List<Match> list = roundMap.computeIfAbsent(f.round(), k -> new ArrayList<>());
                for (Match m : f.matches()) {
                    list.add(new Match(m.getHome(), m.getAway(), f.round(), Stage.REGIONAL));
                }
            }
        }

        List<Fixture> result = new ArrayList<>();
        for (Map.Entry<Integer, List<Match>> entry : roundMap.entrySet()) {
            result.add(new Fixture(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    @Override
    public Outcome resolve(List<Match> matches) {
        List<Team> qualifiers = new ArrayList<>();
        List<Team> eliminated = new ArrayList<>();

        for (Region region : regions) {
            List<Team> regionTeams = region.getTeams();
            List<Match> regionMatches = matches.stream()
                    .filter(m -> regionTeams.contains(m.getHome()) && regionTeams.contains(m.getAway()))
                    .toList();

            List<Team> sorted = standings.sort(regionTeams, regionMatches);
            if (!sorted.isEmpty()) {
                qualifiers.add(sorted.get(0));
                eliminated.addAll(sorted.subList(1, sorted.size()));
            }
        }

        List<Fixture> nationalFixtures = nationalFormat.generateFixtures(qualifiers);
        List<Match> nationalMatches = new ArrayList<>();
        int baseRound = matches.isEmpty() ? 1 : matches.get(matches.size() - 1).getRound() + 1;

        for (Fixture f : nationalFixtures) {
            for (Match m : f.matches()) {
                m.setRound(baseRound + f.round());
                m.setStage(Stage.NATIONAL);
                simulator.simulate(m);
                standings.update(m);
                nationalMatches.add(m);
            }
        }

        Outcome nationalOutcome = nationalFormat.resolve(nationalMatches);

        List<Team> finalRanked = new ArrayList<>(nationalOutcome.rankedTeams());
        finalRanked.addAll(standings.sort(eliminated, matches));

        return new Outcome(finalRanked, nationalOutcome.qualifiers());
    }
}
