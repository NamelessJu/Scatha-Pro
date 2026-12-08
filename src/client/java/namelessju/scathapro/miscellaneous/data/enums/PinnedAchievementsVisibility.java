package namelessju.scathapro.miscellaneous.data.enums;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.miscellaneous.data.DisplayTextProvider;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;

public enum PinnedAchievementsVisibility implements DisplayTextProvider
{
    COPY_MAIN_OVERLAY("As Main Overlay", scathaPro -> scathaPro.mainOverlay.isVisibleSelf()),
    CRYSTAL_HOLLOWS("In Crystal Hollows", scathaPro -> scathaPro.hypixelContextManager.isInCrystalHollows()),
    ALWAYS("Always", _ -> true);

    private final String displayName;
    public final Function<ScathaPro, Boolean> visibilityFunction;

    PinnedAchievementsVisibility(String displayName, Function<ScathaPro, Boolean> visibilityFunction)
    {
        this.displayName = displayName;
        this.visibilityFunction = visibilityFunction;
    }

    @Override
    public @NonNull String getDisplayText()
    {
        return displayName;
    }
}