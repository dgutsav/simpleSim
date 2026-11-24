package leaguesystem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class PromotionRelegation {
    private final boolean crossRegionPooled;
    private final MatchSimulator simulator;
    private PromotionRelegationResult lastResult = new PromotionRelegationResult();

    public PromotionRelegation() {
        this(false, new DefaultMatchSimulator());
    }

    public PromotionRelegation(boolean crossRegionPooled) {
        this(crossRegionPooled, new DefaultMatchSimulator());
    }

    public PromotionRelegation(boolean crossRegionPooled, MatchSimulator simulator) {
        this.crossRegionPooled = crossRegionPooled;
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
    }

    public boolean isCrossRegionPooled() {
        return crossRegionPooled;
    }

    public PromotionRelegationResult getLastResult() {
        return lastResult;
    }

    public PromotionRelegationResult apply(Pyramid pyramid, Map<League, Standings> standingsMap) {
        lastResult = new PromotionRelegationResult();
        List<Tier> tiers = pyramid.getTiers();

        for (int i = 0; i < tiers.size() - 1; i++) {
            Tier upper = tiers.get(i);
            Tier lower = tiers.get(i + 1);
            applyBetween(upper, lower, standingsMap, lastResult);
        }

        return lastResult;
    }

    private void applyBetween(Tier upper, Tier lower, Map<League, Standings> standingsMap, PromotionRelegationResult result) {
        List<Team> autoRelTeams = new ArrayList<>();
        List<Team> playoffRelTeams = new ArrayList<>();

        for (League upLeague : upper.getLeagues()) {
            Standings s = standingsMap.getOrDefault(upLeague, upLeague.getStandings());
            List<Team> ranked = s.sort(upLeague.getTeams(), upLeague.getAllMatches());

            int autoRelCount = Math.min(upper.getAutoRelegate(), ranked.size());
            int playoffRelCount = Math.min(upper.getPlayoffRelegate(), Math.max(0, ranked.size() - autoRelCount));

            int totalRel = autoRelCount + playoffRelCount;
            int startRelIdx = ranked.size() - totalRel;

            for (int k = 0; k < playoffRelCount; k++) {
                playoffRelTeams.add(ranked.get(startRelIdx + k));
            }
            for (int k = 0; k < autoRelCount; k++) {
                Team rel = ranked.get(ranked.size() - autoRelCount + k);
                autoRelTeams.add(rel);
                result.addAutoRelegated(rel);
            }
        }

        List<Team> autoPromTeams = new ArrayList<>();
        List<Team> playoffPromTeams = new ArrayList<>();

        for (League lowLeague : lower.getLeagues()) {
            Standings s = standingsMap.getOrDefault(lowLeague, lowLeague.getStandings());
            List<Team> ranked = s.sort(lowLeague.getTeams(), lowLeague.getAllMatches());

            int autoPromCount = Math.min(lower.getAutoPromote(), ranked.size());
            int playoffPromCount = Math.min(lower.getPlayoffPromote(), Math.max(0, ranked.size() - autoPromCount));

            for (int k = 0; k < autoPromCount; k++) {
                Team prom = ranked.get(k);
                autoPromTeams.add(prom);
                result.addAutoPromoted(prom);
            }
            for (int k = 0; k < playoffPromCount; k++) {
                playoffPromTeams.add(ranked.get(autoPromCount + k));
            }
        }

        // Handle Playoff ties between upper and lower playoff teams
        int playoffPairs = Math.min(playoffRelTeams.size(), playoffPromTeams.size());
        for (int p = 0; p < playoffPairs; p++) {
            Team upperPlayoffTeam = playoffRelTeams.get(p);
            Team lowerPlayoffTeam = playoffPromTeams.get(p);

            PlayoffSeries series = new PlayoffSeries(2, upperPlayoffTeam, lowerPlayoffTeam, simulator);
            Team winner = series.play();

            if (winner.equals(lowerPlayoffTeam)) {
                // Lower team wins promotion!
                result.addPlayoffPromoted(lowerPlayoffTeam);
                result.addPlayoffRelegated(upperPlayoffTeam);
                moveTeam(upperPlayoffTeam, upper, lower);
                moveTeam(lowerPlayoffTeam, lower, upper);
            }
        }

        // If lower tier has internal promotion playoffs (e.g. upper has 0 playoffRel, but lower has playoffPromote)
        if (upper.getPlayoffRelegate() == 0 && playoffPromTeams.size() >= 2) {
            PlayoffFormat internalPlayoff = new PlayoffFormat(playoffPromTeams.size(), 1, simulator);
            Outcome playoffOutcome = internalPlayoff.resolve(List.of());
            if (!playoffOutcome.qualifiers().isEmpty()) {
                Team promWinner = playoffOutcome.qualifiers().get(0);
                result.addPlayoffPromoted(promWinner);
                autoPromTeams.add(promWinner);
            }
        }

        // Swap auto promoted and auto relegated teams
        for (Team t : autoRelTeams) {
            moveTeam(t, upper, lower);
        }
        for (Team t : autoPromTeams) {
            moveTeam(t, lower, upper);
        }
    }

    private void moveTeam(Team team, Tier fromTier, Tier toTier) {
        team.setTier(toTier.getLevel());

        // Remove from current league
        for (League l : fromTier.getLeagues()) {
            l.removeTeam(team);
        }

        // Add to destination league
        List<League> targetLeagues = toTier.getLeagues();
        if (targetLeagues.isEmpty()) return;

        League targetLeague = null;
        if (crossRegionPooled && team.getRegion() != null) {
            for (League l : targetLeagues) {
                if (l.getName().equalsIgnoreCase(team.getRegion()) ||
                    l.getId().equalsIgnoreCase(team.getRegion())) {
                    targetLeague = l;
                    break;
                }
            }
        }

        if (targetLeague == null) {
            // Find league with fewest teams
            targetLeague = targetLeagues.stream()
                    .min(Comparator.comparingInt(l -> l.getTeams().size()))
                    .orElse(targetLeagues.get(0));
        }

        targetLeague.addTeam(team);
    }
}
