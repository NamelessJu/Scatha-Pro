package namelessju.scathapro.miscellaneous.data.enums;

import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.NullMarked;

import java.util.Arrays;

@NullMarked
public enum Rarity
{
    UNKNOWN("", "Unknown Rarity", Style.EMPTY.withColor(TextColor.GRAY).withItalic(true)),
    COMMON("COMMON", "Common", Style.EMPTY.withColor(TextColor.WHITE)),
    UNCOMMON("UNCOMMON", "Uncommon", Style.EMPTY.withColor(TextColor.GREEN)),
    RARE("RARE", "Rare", Style.EMPTY.withColor(TextColor.BLUE)),
    EPIC("EPIC", "Epic", Style.EMPTY.withColor(TextColor.DARK_PURPLE)),
    LEGENDARY("LEGENDARY", "Legendary", Style.EMPTY.withColor(TextColor.GOLD)),
    MYTHIC("MYTHIC", "Mythic", Style.EMPTY.withColor(TextColor.LIGHT_PURPLE));

    public static final Rarity[] KNOWN_RARITIES
        = Arrays.stream(values()).filter(rarity -> rarity != UNKNOWN).toArray(Rarity[]::new);

    /** The tier string as used by Hypixel in pet item data */
    public final String petTierID;
    public final String rarityName;
    public final Style style;

    Rarity(String petTierID, String rarityName, Style style)
    {
        this.petTierID = petTierID;
        this.rarityName = rarityName;
        this.style = style;
    }
}