package namelessju.scathapro.achievements;

import namelessju.scathapro.sounds.SoundData;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public enum AchievementType
{
    NORMAL(null, null, null, LockedVisibility.VISIBLE, null),
    SECRET("Secret", "S", Style.EMPTY.withColor(TextColor.AQUA), LockedVisibility.TITLE_ONLY,
        SoundData.scathaPro("achievements.unlock", 0.9f, 0.749154f)),
    BONUS("BONUS", "B", Style.EMPTY.withColor(TextColor.YELLOW), LockedVisibility.HIDDEN,
        SoundData.vanilla("ui.toast.challenge_complete", 0.75f, 1.259921f)),
    HIDDEN("HIDDEN", "H", Style.EMPTY.withColor(TextColor.RED), LockedVisibility.HIDDEN,
        SoundData.vanilla("ui.toast.challenge_complete", 0.75f, 0.749154f)),
    LEGACY("LEGACY", "L", Style.EMPTY.withColor(TextColor.DARK_PURPLE), LockedVisibility.HIDDEN, null);

    private static final SoundData DEFAULT_UNLOCK_SOUND = SoundData.scathaPro("achievements.unlock", 0.9f, 1f);

    public final @Nullable String typeName;
    public final @Nullable String typeNameShort;
    public final @Nullable Style style;
    public final AchievementType.@NonNull LockedVisibility lockedVisibility;
    private final @Nullable SoundData unlockSound;

    AchievementType(@Nullable String typeName, @Nullable String typeNameShort, @Nullable Style style, AchievementType.@NonNull LockedVisibility lockedVisibility, @Nullable SoundData unlockSound)
    {
        this.typeName = typeName;
        this.typeNameShort = typeNameShort;
        this.style = style;
        this.lockedVisibility = lockedVisibility;
        this.unlockSound = unlockSound;
    }

    public @NonNull SoundData getUnlockSound()
    {
        if (unlockSound != null) return unlockSound;
        return DEFAULT_UNLOCK_SOUND;
    }

    public @NonNull Component getNameComponent()
    {
        if (typeName == null) return CommonComponents.EMPTY;
        return Component.literal(typeName).setStyle(style != null ? style : Style.EMPTY);
    }

    public @NonNull Component getShortNameComponent()
    {
        if (typeNameShort == null) return CommonComponents.EMPTY;
        return Component.literal(typeNameShort).setStyle(style != null ? style : Style.EMPTY);
    }

    @Override
    public String toString()
    {
        return typeName != null ? typeName : "Unnamed achievement type";
    }

    public enum LockedVisibility
    {
        VISIBLE, TITLE_ONLY, HIDDEN
    }
}