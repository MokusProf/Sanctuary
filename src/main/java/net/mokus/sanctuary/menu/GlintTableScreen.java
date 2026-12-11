package net.mokus.sanctuary.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.mokus.sanctuary.Sanctuary;


public class GlintTableScreen extends AbstractContainerScreen<GlintTableMenu> {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "textures/gui/glint_table.png");

    private static final Identifier SLOT = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID,"container/glint_table/glint_table_slot");
    private static final Identifier SLOT_DISABLED = Identifier.withDefaultNamespace("container/enchanting_table/enchantment_slot_disabled");
    private static final Identifier SLOT_HIGHLIGHTED = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID,"container/glint_table/glint_table_slot_highlighted");

    
    private static final String[] NAMES = {"Default", "Sheen", "Chains", "Script", "Confetti"};

    private static final int ROWS = 3;
    private static final int LIST_X = 62;
    private static final int LIST_Y = 12;
    private static final int ROW_WIDTH = 73;
    private static final int ROW_HEIGHT = 19;

    private final ImageButton[] buttons = new ImageButton[ROWS];
    private int scroll;

    public GlintTableScreen(GlintTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        WidgetSprites sprites = new WidgetSprites(SLOT, SLOT_DISABLED, SLOT_HIGHLIGHTED);
        for (int row = 0; row < ROWS; row++) {
            final int rowIndex = row;
            buttons[row] = addRenderableWidget(new ImageButton(leftPos + LIST_X, topPos + LIST_Y + row * ROW_HEIGHT, ROW_WIDTH, ROW_HEIGHT, sprites,
                    button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, scroll + rowIndex), Component.empty()));
        }
        updateRows();
    }

    private void updateRows() {
        for (int row = 0; row < ROWS; row++) {
            boolean exists = scroll + row < GlintTableMenu.TYPES;
            buttons[row].visible = exists;
            buttons[row].active = exists;
        }
    }

    private static Component name(int index) {
        return Component.literal(index < NAMES.length ? NAMES[index] : "Glint " + index);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, GlintTableMenu.TYPES - ROWS);
        boolean inList = mouseX >= leftPos + LIST_X && mouseX < leftPos + LIST_X + ROW_WIDTH
                && mouseY >= topPos + LIST_Y && mouseY < topPos + LIST_Y + ROWS * ROW_HEIGHT;

        if (max > 0 && inList) {
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, max);
            updateRows();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        EnchantmentNames names = EnchantmentNames.getInstance();

        for (int row = 0; row < ROWS; row++) {
            int index = scroll + row;
            if (index >= GlintTableMenu.TYPES) break;

            int x = leftPos + LIST_X;
            int y = topPos + LIST_Y + row * ROW_HEIGHT;
            boolean selected = index == menu.getSelected();
            boolean hovered = buttons[row].isHoveredOrFocused();

            if (selected) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHTED, x, y, ROW_WIDTH, ROW_HEIGHT);
            }

            int nameColor = selected ? 0xFF85004a : hovered ? 0xFFf30068 : 0xFFFFFFFF;
            guiGraphics.drawString(font, name(index), x + 6, y + 2, nameColor, true);

            names.initSeed(index * 7919L + 13L);
            FormattedText galactic = names.getRandomName(font, ROW_WIDTH - 12);
            guiGraphics.drawString(font, Language.getInstance().getVisualOrder(galactic), x + 6, y + 10, selected ? 0xFF85004a : 0xFFf30068, false);
        }

        if (GlintTableMenu.TYPES > ROWS) {
            int max = GlintTableMenu.TYPES - ROWS;
            int trackX = leftPos + LIST_X + ROW_WIDTH + 2;
            int trackY = topPos + LIST_Y;
            int trackHeight = ROWS * ROW_HEIGHT;
            int thumbHeight = Math.max(8, trackHeight * ROWS / GlintTableMenu.TYPES);
            int thumbY = trackY + (trackHeight - thumbHeight) * scroll / max;

            guiGraphics.fill(trackX, trackY, trackX + 4, trackY + trackHeight, 0xFF303030);
            guiGraphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, 0xFFA0A0A0);
        }

        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }
}