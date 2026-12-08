package namelessju.scathapro.miscellaneous.data.enums;

import namelessju.scathapro.miscellaneous.data.DisplayTextProvider;
import org.jspecify.annotations.NonNull;

public enum SecondaryWormStatsType implements DisplayTextProvider
{
    PER_LOBBY("Lobby"),
    PER_SESSION("Game Session"),
    PER_DAY("IRL Day");

    private final @NonNull String displayName;

    SecondaryWormStatsType(@NonNull String displayName)
    {
        this.displayName = displayName;
    }

    @Override
    public @NonNull String getDisplayText()
    {
        return displayName;
    }
}