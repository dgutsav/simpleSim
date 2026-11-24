package leaguesystem;

@FunctionalInterface
public interface BonusRule {
    int bonus(Match match, Team team);
}
