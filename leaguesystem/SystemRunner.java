package leaguesystem;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class SystemRunner {
    public static void main(String[] args) {
        String configPath = (args.length > 0 && !args[0].isBlank()) ? args[0] : "presets/sample_pyramid.json";
        int startYear = (args.length > 1) ? Integer.parseInt(args[1]) : 2024;
        int endYear = (args.length > 2) ? Integer.parseInt(args[2]) : 2026;

        System.out.println("==================================================");
        System.out.println("       FOOTBALL LEAGUE MANAGEMENT SYSTEM          ");
        System.out.println("==================================================");
        System.out.println("Loading configuration from: " + configPath);

        try {
            PyramidSpec spec = LeagueConfig.load(Path.of(configPath));
            System.out.println("Loaded Pyramid Spec: " + spec.getName());

            Pyramid pyramid = LeagueConfig.build(spec);
            System.out.printf("Built Pyramid with %d tiers%n%n", pyramid.size());

            SeasonHistory history = new SeasonHistory();

            for (int year = startYear; year <= endYear; year++) {
                System.out.printf("--- STARTING SEASON %d ---%n", year);
                Season season = new Season(year, pyramid);
                season.run();
                history.record(season);

                for (Tier tier : pyramid.getTiers()) {
                    System.out.printf("%n[Tier %d]%n", tier.getLevel());
                    for (League league : tier.getLeagues()) {
                        System.out.printf("League: %s (%s)%n", league.getName(), league.getId());
                        System.out.println("Pos  Team                     P   W   D   L   GF  GA  GD  PTS");
                        System.out.println("---------------------------------------------------------");

                        Standings s = season.getStandingsMap().get(league);
                        List<Team> sorted = s.sort(league.getTeams(), league.getAllMatches());
                        for (int i = 0; i < sorted.size(); i++) {
                            Team t = sorted.get(i);
                            System.out.printf("%-4d %-24s %2d  %2d  %2d  %2d  %3d %3d %4d  %3d%n",
                                    (i + 1), t.getName(), t.getPlayed(), t.getWon(), t.getDrawn(), t.getLost(),
                                    t.getGoalsFor(), t.getGoalsAgainst(), t.getGoalDifference(), t.getPoints());
                        }
                    }
                }

                PromotionRelegationResult prResult = season.getPromotionRelegationResult();
                if (prResult != null) {
                    System.out.println("\n[Promotion & Relegation Summary]");
                    System.out.print("Auto-Promoted: ");
                    if (prResult.getAutoPromoted().isEmpty()) System.out.println("None");
                    else System.out.println(String.join(", ", prResult.getAutoPromoted().stream().map(Team::getName).toList()));

                    System.out.print("Playoff-Promoted: ");
                    if (prResult.getPlayoffPromoted().isEmpty()) System.out.println("None");
                    else System.out.println(String.join(", ", prResult.getPlayoffPromoted().stream().map(Team::getName).toList()));

                    System.out.print("Auto-Relegated: ");
                    if (prResult.getAutoRelegated().isEmpty()) System.out.println("None");
                    else System.out.println(String.join(", ", prResult.getAutoRelegated().stream().map(Team::getName).toList()));

                    System.out.print("Playoff-Relegated: ");
                    if (prResult.getPlayoffRelegated().isEmpty()) System.out.println("None");
                    else System.out.println(String.join(", ", prResult.getPlayoffRelegated().stream().map(Team::getName).toList()));
                }
                System.out.println("\n--------------------------------------------------");
            }

            // Print history for first team in tier 1
            Team sampleTeam = pyramid.getTier(1).getLeagues().get(0).getTeams().get(0);
            System.out.printf("%n=== Historical Performance: %s ===%n", sampleTeam.getName());
            List<TeamSeasonRecord> teamRecords = history.teamHistory(sampleTeam);
            for (TeamSeasonRecord rec : teamRecords) {
                System.out.println("  " + rec);
            }

        } catch (Exception e) {
            System.err.println("Execution failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
