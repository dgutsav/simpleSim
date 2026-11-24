package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GroupKnockoutFormat implements Format {
    private final int groupCount;
    private final int advancePerGroup;
    private final Standings standings;
    private final MatchSimulator simulator;

    public GroupKnockoutFormat(int groupCount, int advancePerGroup) {
        this(groupCount, advancePerGroup, new Standings(), new DefaultMatchSimulator());
    }

    public GroupKnockoutFormat(int groupCount, int advancePerGroup, Standings standings, MatchSimulator simulator) {
        this.groupCount = Math.max(1, groupCount);
        this.advancePerGroup = Math.max(1, advancePerGroup);
        this.standings = standings == null ? new Standings() : standings;
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
    }

    public int getGroupCount() {
        return groupCount;
    }

    public int getAdvancePerGroup() {
        return advancePerGroup;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        if (teams == null || teams.isEmpty()) {
            return List.of();
        }

        List<List<Team>> groups = new ArrayList<>();
        for (int i = 0; i < groupCount; i++) {
            groups.add(new ArrayList<>());
        }
        for (int i = 0; i < teams.size(); i++) {
            groups.get(i % groupCount).add(teams.get(i));
        }

        Map<Integer, List<Match>> roundMap = new LinkedHashMap<>();
        RoundRobinFormat rr = new RoundRobinFormat(false, standings);

        for (List<Team> group : groups) {
            List<Fixture> groupFixtures = rr.generateFixtures(group);
            for (Fixture f : groupFixtures) {
                List<Match> list = roundMap.computeIfAbsent(f.round(), k -> new ArrayList<>());
                for (Match m : f.matches()) {
                    list.add(new Match(m.getHome(), m.getAway(), f.round(), Stage.GROUP));
                }
            }
        }

        List<Fixture> fixtures = new ArrayList<>();
        for (Map.Entry<Integer, List<Match>> entry : roundMap.entrySet()) {
            fixtures.add(new Fixture(entry.getKey(), entry.getValue()));
        }
        return fixtures;
    }

    @Override
    public Outcome resolve(List<Match> matches) {
        Map<Integer, List<Match>> groupMatches = new HashMap<>();
        Map<Team, Integer> teamToGroup = new HashMap<>();
        Set<Team> allTeams = new LinkedHashSet<>();

        // Group discovery based on match connectivity
        for (Match m : matches) {
            allTeams.add(m.getHome());
            allTeams.add(m.getAway());
        }

        // Partition teams into connected components (groups)
        List<Set<Team>> groups = new ArrayList<>();
        for (Team t : allTeams) {
            Set<Team> found = null;
            for (Set<Team> g : groups) {
                if (g.contains(t)) {
                    found = g;
                    break;
                }
            }
            if (found == null) {
                found = new LinkedHashSet<>();
                groups.add(found);
            }
            found.add(t);
            for (Match m : matches) {
                if (m.involves(t)) {
                    found.add(m.getOpponent(t));
                }
            }
        }

        List<Team> qualifiers = new ArrayList<>();
        List<Team> eliminatedInGroups = new ArrayList<>();

        for (Set<Team> groupSet : groups) {
            List<Team> groupTeams = new ArrayList<>(groupSet);
            List<Match> ms = matches.stream()
                    .filter(m -> groupSet.contains(m.getHome()) && groupSet.contains(m.getAway()))
                    .toList();
            List<Team> sorted = standings.sort(groupTeams, ms);

            int advance = Math.min(advancePerGroup, sorted.size());
            qualifiers.addAll(sorted.subList(0, advance));
            eliminatedInGroups.addAll(sorted.subList(advance, sorted.size()));
        }

        // Knockout phase
        PlayoffFormat playoff = new PlayoffFormat(qualifiers.size(), 1, simulator);
        List<Fixture> koFixtures = playoff.generateFixtures(qualifiers);
        List<Match> koMatches = new ArrayList<>();
        for (Fixture f : koFixtures) {
            for (Match m : f.matches()) {
                simulator.simulate(m);
                koMatches.add(m);
            }
        }
        Outcome koOutcome = playoff.resolve(koMatches);

        List<Team> finalRanked = new ArrayList<>(koOutcome.rankedTeams());
        finalRanked.addAll(standings.sort(eliminatedInGroups, matches));

        return new Outcome(finalRanked, qualifiers);
    }
}
