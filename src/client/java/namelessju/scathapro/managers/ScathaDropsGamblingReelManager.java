package namelessju.scathapro.managers;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.miscellaneous.data.ScathaPetDrop;
import namelessju.scathapro.sounds.instances.ScathaProSound;
import namelessju.scathapro.util.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@NullMarked
public class ScathaDropsGamblingReelManager
{
    private static final int MAIN_SLOT_COUNT = 20;
    private static final int START_END_EXTRA_SLOT_COUNT = 5;
    private static final int WINNING_SLOT_INDEX = START_END_EXTRA_SLOT_COUNT + MAIN_SLOT_COUNT - 1;
    private static final int SLOT_SIZE = 70;
    private static final int SLOT_GAP = 10;
    private static final int Y_OFFSET = 20;

    private static final Identifier BAR_TEXTURE = ScathaPro.identifier("textures/gambling_reel/bar.png");


    private final ScathaPro scathaPro;
    private final @Nullable SlotContent[] slots = new SlotContent[MAIN_SLOT_COUNT + START_END_EXTRA_SLOT_COUNT * 2];
    private final ScathaProSound slotClickSound;

    private boolean isPreview = false;
    private short preRollTicksLeft = 0;
    private short preRollDelayTicksLeft = 0;
    private int animationDuration = 1;
    private int animationTicksLeft = 0;
    private float randomOffset = 0f;
    private int currentSlotIndex = -1;
    private int currentSlotIndexTicks = 0;
    private int nearWinSlotIndex = -1;
    private @Nullable ScathaPetDrop petDrop;
    private boolean hasDroppedBlockBran = false;
    private final List<Component> delayedMessages = new ArrayList<>();

    public ScathaDropsGamblingReelManager(ScathaPro scathaPro)
    {
        this.scathaPro = scathaPro;
        this.slotClickSound = new ScathaProSound(
            scathaPro, Identifier.withDefaultNamespace("ui.button.click"),
            0.8f, 1f
        );
    }

    public void startPreRoll()
    {
        startPreRoll((short) 40, (short) 0);
    }

    /**
     * Starts hiding some things for a short while to prevent spoiling
     * a drop without actually starting the animation yet
     */
    public void startPreRoll(short ticks, short delayTicks)
    {
        preRollTicksLeft = ticks;
        preRollDelayTicksLeft = delayTicks;

        if (shouldHideScreen(scathaPro.minecraft.gui.screen()))
        {
            scathaPro.minecraft.gui.setScreen(null);
        }
    }

    public void startRolling()
    {
        isPreview = false;
        animationDuration = Util.random.nextInt(
            scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.min(),
            scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.max() + 1
        );
        animationTicksLeft = animationDuration;
        randomOffset = scathaPro.config.miscellaneous.dropsGamblingReelApplyRandomOffset.get()
                        ? Util.random.nextFloat(0.1f, 0.9f)
                        : 0.5f;
        currentSlotIndex = -1;
        currentSlotIndexTicks = 0;
        nearWinSlotIndex = -1;

        int firstScathaPetSlotIndex = -1;
        for (int i = 0; i < slots.length; i++)
        {
            SlotContent content = SlotContent.getRandom(scathaPro.config.miscellaneous.dropsGamblingReelScathaPetChance.get());
            if (content == SlotContent.SCATHA_PET && firstScathaPetSlotIndex < 0)
            {
                firstScathaPetSlotIndex = i;
            }
            slots[i] = content;
        }

        if (firstScathaPetSlotIndex >= 0 && scathaPro.config.miscellaneous.dropsGamblingReelPrioritizeNearWin.get())
        {
            nearWinSlotIndex = WINNING_SLOT_INDEX + (Util.random.nextFloat() < 0.5f ? 1 : -1);
            slots[firstScathaPetSlotIndex] = SlotContent.getRandom(scathaPro.config.miscellaneous.dropsGamblingReelScathaPetChance.get());
        }

        if (shouldHideScreen(scathaPro.minecraft.gui.screen()))
        {
            scathaPro.minecraft.gui.setScreen(null);
        }
    }

    public void startRollingPreview()
    {
        startRolling();
        isPreview = true;
    }

    public boolean isRolling()
    {
        return animationTicksLeft > 0;
    }

    public boolean shouldHideDrops()
    {
        return (preRollTicksLeft > 0 && preRollDelayTicksLeft <= 0) || animationTicksLeft > 0;
    }

    public void setPetDrop(@Nullable ScathaPetDrop petDrop)
    {
        setPetDrop(petDrop, true);
    }

    public void setPetDrop(@Nullable ScathaPetDrop petDrop, boolean allowOverride)
    {
        if (!allowOverride && this.petDrop != null) return;
        this.petDrop = petDrop;
    }

    public void setHasDroppedBlockBran(boolean value)
    {
        this.hasDroppedBlockBran = value;
    }

    public void addDelayedChatMessage(Component message)
    {
        this.delayedMessages.add(message);
    }

    public void reset()
    {
        preRollTicksLeft = 0;
        preRollDelayTicksLeft = 0;
        animationTicksLeft = 0;
        currentSlotIndex = -1;
        currentSlotIndexTicks = 0;
        hasDroppedBlockBran = false;

        for (Component message : delayedMessages)
        {
            scathaPro.chatManager.sendChatMessage(message, false);
        }
        delayedMessages.clear();

        if (petDrop != null) petDrop.trigger(scathaPro);
        petDrop = null;
    }

    public boolean shouldHideScreen(@Nullable Screen screen)
    {
        if (!shouldHideDrops()) return false;
        return screen instanceof AbstractContainerScreen;
    }

    public void tick()
    {
        if (preRollTicksLeft > 0) preRollTicksLeft --;
        if (preRollDelayTicksLeft > 0) preRollDelayTicksLeft --;

        if (animationTicksLeft <= 0) return;

        animationTicksLeft = (short) (Math.min(animationTicksLeft, animationDuration) - 1);
        if (animationTicksLeft <= 0)
        {
            reset();
            return;
        }

        currentSlotIndexTicks++;

        float scrollProgress = getScrollProgress(
            Mth.clamp((float) (animationDuration - animationTicksLeft) / animationDuration, 0f, 1f)
        );

        int selectedSlotIndex = -1;

        for (int i = 0; i < slots.length; i++)
        {
            if (getSlotRelativeX(i, scrollProgress) < SLOT_GAP / 2f)
            {
                selectedSlotIndex = i;
            }
        }

        if (selectedSlotIndex != currentSlotIndex)
        {
            currentSlotIndex = selectedSlotIndex;
            currentSlotIndexTicks = 0;
            slotClickSound.setPitch(
                0.7f + Mth.lerp(scrollProgress, 0.6f, 0f) + Mth.lerp(Util.random.nextFloat(), -0.1f, 0.1f)
            );
            scathaPro.soundManager.play(slotClickSound);
        }
    }

    public void extractHudRenderState(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker)
    {
        if (animationTicksLeft <= 0) return;

        int guiScale = scathaPro.minecraft.getWindow().getGuiScale();
        int guiMaxScale = scathaPro.minecraft.getWindow().calculateScale(0, false);
        float scale = Math.max(guiMaxScale - Mth.floor(guiMaxScale * 0.334f), 1)
            * scathaPro.config.miscellaneous.dropsGamblingReelScaleMultiplier.get();
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(true);
        float ticksLeft = animationTicksLeft - partialTicks;
        float ticksPassed = animationDuration - ticksLeft;
        float slotTicks = currentSlotIndexTicks + partialTicks;
        float progress = Mth.clamp(ticksPassed / animationDuration, 0f, 1f);
        float scrollProgress = getScrollProgress(progress);
        int alpha = Math.round(
            Math.min(
                Mth.clamp(ticksPassed * (1f/6f), 0f, 1f), // fade in
                petDrop == null ? Mth.clamp(ticksLeft * 0.2f, 0f, 1f) : 1f // fade out
            )
            * 255f
        );
        float halfGuiWidth = guiGraphics.guiWidth() / 2f;
        float scaledHalfGuiWidth = (halfGuiWidth*guiScale)/scale;
        float halfGuiHeight = guiGraphics.guiHeight() / 2f;
        float halfSlotSize = SLOT_SIZE / 2f;

        guiGraphics.nextStratum();
        guiGraphics.fill(0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), ARGB.black(Math.round(alpha * (0xA0 / 255f))));
        guiGraphics.nextStratum();

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(halfGuiWidth, halfGuiHeight);
        guiGraphics.pose().scale(1f/guiScale);
        guiGraphics.pose().scale(scale);

        Component dropName = null;

        for (int i = 0; i < slots.length; i++)
        {
            float x = getSlotRelativeX(i, scrollProgress);
            if (x + scaledHalfGuiWidth + SLOT_SIZE < 0 || x >= scaledHalfGuiWidth) continue;

            float alphaMultiplier = Mth.clampedMap(Mth.abs(x + halfSlotSize), 150f, 350f, 1f, 0f);
            if (alphaMultiplier <= 0f) continue;

            boolean isTargetSlot = i == WINNING_SLOT_INDEX;

            SlotContent slot;
            if (isTargetSlot)
            {
                if (petDrop != null) slot = SlotContent.SCATHA_PET;
                else if (hasDroppedBlockBran) slot = SlotContent.BLOCK_BRAN;
                else slot = SlotContent.BASE_DROPS;
            }
            else
            {
                if (nearWinSlotIndex >= 0 && i == nearWinSlotIndex && petDrop == null)
                {
                    slot = SlotContent.SCATHA_PET;
                }
                else slot = this.slots[i];
            }

            if (i == currentSlotIndex)
            {
                if (isTargetSlot && isPreview) dropName = Component.literal("<Dropped Item>")
                    .setStyle(Style.EMPTY.withColor(TextColor.YELLOW).withItalic(true));
                else dropName = slot != null
                    ? slot.name
                    : Component.literal("MISSING SLOT").withColor(TextColor.RED);
            }

            if (slot == null || isTargetSlot && isPreview)
            {
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(x + halfSlotSize, Y_OFFSET);
                guiGraphics.pose().scale(3f);
                guiGraphics.centeredText(scathaPro.minecraft.font, "?", 0, -4, ARGB.white(Math.round(alpha * alphaMultiplier)));
                guiGraphics.pose().popMatrix();
                continue;
            }

            guiGraphics.pose().pushMatrix();
            if (i == currentSlotIndex)
            {
                float maxSize = (float) (SLOT_SIZE + SLOT_GAP*2*0.75) / SLOT_SIZE;
                float distanceFromCenter = x+halfSlotSize;
                float fadeX = Mth.clampedMap(
                    isTargetSlot ? Math.max(distanceFromCenter, 0f) : Math.abs(distanceFromCenter),
                    halfSlotSize * 0.5f, halfSlotSize, 0f, 1f
                );
                float scaleIncreaseT = 1 - (fadeX*fadeX);
                guiGraphics.pose().translate(x + halfSlotSize, Y_OFFSET);
                guiGraphics.pose().scale(Mth.clampedLerp(scaleIncreaseT, 1f, maxSize));
                guiGraphics.pose().translate(-halfSlotSize, -halfSlotSize);
            }
            else guiGraphics.pose().translate(x, -halfSlotSize + Y_OFFSET);

            guiGraphics.pose().translate(halfSlotSize, halfSlotSize);
            guiGraphics.pose().scale(slot.textureProvider.getScale());
            guiGraphics.pose().translate(-halfSlotSize, -halfSlotSize);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, slot.textureProvider.getIdentifier(),
                0, 0, 0, 0, SLOT_SIZE, SLOT_SIZE,
                slot.textureProvider.getWidth(), slot.textureProvider.getHeight(),
                slot.textureProvider.getWidth(), slot.textureProvider.getHeight(),
                ARGB.white(Math.round(alpha * alphaMultiplier))
            );

            guiGraphics.pose().popMatrix();
        }

        guiGraphics.nextStratum();

        int barWidth = 16;
        int barHeight = 128;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BAR_TEXTURE,
            -barWidth/2, -barHeight/2 + Y_OFFSET, 0, 0,
            barWidth, barHeight, barWidth, barHeight, barWidth, barHeight,
            ARGB.white(alpha)
        );

        float a = Mth.clamp(slotTicks / 8f, 0f, 1f) - 1f;
        float textAnimT = -Math.abs(a*a*a) + 1f;
        float textScale = Mth.lerp(textAnimT, 2.2f, 1.5f);
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(0, -halfSlotSize - 30 - scathaPro.minecraft.font.lineHeight * textScale * 0.5f + Y_OFFSET);
        guiGraphics.pose().scale(textScale);
        guiGraphics.centeredText(scathaPro.minecraft.font,
            dropName != null ? dropName : Component.literal("NO SLOT SELECTED").withColor(TextColor.RED),
            0, 0, ARGB.white(Math.round(alpha * Mth.lerp(textAnimT, 0.5f, 1f)))
        );
        guiGraphics.pose().popMatrix();

        guiGraphics.pose().popMatrix();
    }

    private float getSlotRelativeX(int slotIndex, float scrollProgress)
    {
        return (slotIndex - START_END_EXTRA_SLOT_COUNT) * (SLOT_SIZE + SLOT_GAP) // put slots next to each other
            - (MAIN_SLOT_COUNT - 1) * (SLOT_SIZE + SLOT_GAP) * scrollProgress // scroll animation
            - SLOT_SIZE * randomOffset; // offset from start of slot
    }

    private float getScrollProgress(float animationProgress)
    {
        float a = animationProgress - 1f;
        return -(a*a*a*a) + 1f;
    }


    private enum SlotContent
    {
        BASE_DROPS(30,
            Component.literal("Worm Membranes & Gemstones").withColor(TextColor.WHITE),
            new CachedTextureProvider(ScathaPro.identifier("textures/gambling_reel/base_drops.png"), 512, 512, 1f)
        ),
        BLOCK_BRAN(20,
            Component.literal("Dwarven O's Block Bran").withColor(TextColor.GREEN),
            new CachedTextureProvider(ScathaPro.identifier("textures/generic/block_bran.png"), 256, 256, 0.82f)
        ),
        SCATHA_PET(0,
            Component.literal("Scatha Pet").withColor(TextColor.YELLOW),
            new CachedTextureProvider(
                ScathaPro.identifier("textures/gambling_reel/scatha_pet_highlighted.png"), 256, 256, 1f
            )
        );

        private static int WEIGHT_SUM = -1;

        private static void updateWeights()
        {
            int weightSum = 0;
            for (SlotContent slotContent : SlotContent.values())
            {
                weightSum += Math.max(slotContent.weight, 0);
            }
            WEIGHT_SUM = weightSum;
        }

        private final int weight;
        public final Component name;
        public final TextureProvider textureProvider;

        SlotContent(int weight, Component name, TextureProvider textureProvider)
        {
            this.weight = weight;
            this.name = name;
            this.textureProvider = textureProvider;
        }

        public static SlotContent getRandom(float scathaPetChance)
        {
            if (Util.random.nextFloat() < scathaPetChance)
            {
                return SlotContent.SCATHA_PET;
            }

            if (WEIGHT_SUM < 0) updateWeights();

            int rngValue = Util.random.nextInt(WEIGHT_SUM);
            for (SlotContent slotContent : SlotContent.values())
            {
                rngValue -= Math.max(slotContent.weight, 0);
                if (rngValue < 0) return slotContent;
            }
            return BASE_DROPS; // should never happen but I gotta keep the compiler happy
        }

        private interface TextureProvider
        {
            Identifier getIdentifier();

            int getWidth();

            int getHeight();

            float getScale();
        }

        private record CachedTextureProvider(Identifier identifier, int width, int height,
                                             float scale) implements TextureProvider
        {
            @Override
            public Identifier getIdentifier()
            {
                return identifier;
            }

            @Override
            public int getWidth()
            {
                return width;
            }

            @Override
            public int getHeight()
            {
                return height;
            }

            @Override
            public float getScale()
            {
                return scale;
            }
        }
    }
}