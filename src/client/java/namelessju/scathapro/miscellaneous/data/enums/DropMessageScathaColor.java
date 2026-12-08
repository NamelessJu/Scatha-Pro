package namelessju.scathapro.miscellaneous.data.enums;

import namelessju.scathapro.miscellaneous.data.DisplayTextProvider;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.NonNull;

public enum DropMessageScathaColor implements DisplayTextProvider
{
    YELLOW("Yellow", TextColor.YELLOW),
    GOLD("Gold", TextColor.GOLD);

    private final String displayName;
    public final TextColor color;

    DropMessageScathaColor(String displayName, TextColor color)
    {
        this.displayName = displayName;
        this.color = color;
    }

    @Override
    public @NonNull String getDisplayText()
    {
        return displayName;
    }
}