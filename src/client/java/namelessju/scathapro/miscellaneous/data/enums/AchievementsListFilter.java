package namelessju.scathapro.miscellaneous.data.enums;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.achievements.Achievement;
import namelessju.scathapro.miscellaneous.data.DisplayTextProvider;
import org.jspecify.annotations.NullMarked;

@NullMarked
public enum AchievementsListFilter implements DisplayTextProvider
{
    ALL("All",
        (_, _, _) -> true,
        "No achievements found",
        false
    ),
    LOCKED("Locked",
        (_, _, isUnlocked) -> !isUnlocked,
        "You've unlocked all non-hidden achievements! \\o/",
        false
    ),
    PINNED("Pinned",
        (scathaPro, achievement, _) -> scathaPro.getProfileData().pinnedAchievements.isPinned(achievement),
        "No achievements pinned",
        true
    );

    private final String displayName;
    private final FilterFunction filterFunction;
    public final String emptyListText;
    public final boolean forceShowHiddenAchievements;

    AchievementsListFilter(String displayName, FilterFunction filterFunction, String emptyListText, boolean forceShowHiddenAchievements)
    {
        this.displayName = displayName;
        this.filterFunction = filterFunction;
        this.emptyListText = emptyListText;
        this.forceShowHiddenAchievements = forceShowHiddenAchievements;
    }

    public boolean shouldShow(ScathaPro scathaPro, Achievement achievement, boolean isUnlocked)
    {
        return filterFunction.shouldShow(scathaPro, achievement, isUnlocked);
    }

    @Override
    public String getDisplayText()
    {
        return displayName;
    }

    @FunctionalInterface
    private interface FilterFunction
    {
        boolean shouldShow(ScathaPro scathaPro, Achievement achievement, boolean isUnlocked);
    }
}