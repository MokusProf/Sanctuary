package net.mokus.sanctuary.item.strange;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.mokus.sanctuary.util.SimpleText;

public enum StrangeRank {
    PVP_MASTER("PvP Master", Integer.MIN_VALUE, ChatFormatting.RED),
    KINDFUL("Kindful", -10, ChatFormatting.GREEN),
    HARMLESS("Harmless", -1, ChatFormatting.AQUA),
    STRANGE("Strange", 0, ChatFormatting.GOLD),
    IRRATIONAL("Irrational", 3, ChatFormatting.GRAY),
    BROKE("Broke Mf", 4, ChatFormatting.DARK_GRAY),
    GRANDDAD("Grand dad", 7, ChatFormatting.YELLOW),
    LORE_RELEVANT("Lore Relevant", 8, ChatFormatting.GREEN),
    UwU("UwU", 35, ChatFormatting.AQUA),
    SIXSEVEN("Grow Up", 67, ChatFormatting.DARK_GREEN),
    BLAHAJ("Blåhaj", 68, new int[]{0x5BCEFA,0xF5A9B8, 0xFFFFFF}),
    SERVER_CLEARING("Server-Clearing", 100, ChatFormatting.RED),
    APOSTATE("Apostate", 150, ChatFormatting.DARK_RED),
    PIRATES_OWN("Pirate's Treasure", 200, ChatFormatting.LIGHT_PURPLE),
    FORGOTTEN("Forgone", 250, new int[]{0xD60270,0x9B4F96, 0x0038A8}),
    ABYSS("Abyss", 300, ChatFormatting.BLUE),
    APOCALYPTIC("Apocalyptic", 500, ChatFormatting.DARK_BLUE),
    MILLENNIUM("Millennium", 1000, new int[]{0xFF3030, 0xFFD700, 0x30FF60, 0x30B0FF}, true),
    LITERALLY("Literally", 1984, new int[]{0x880808, 0x000000}),
    AURA_FARMER("Aura Farmer", 1985, new int[]{0x000000, 0x555555}),
    MURDER_HOBO("Murder Hobo", 2500, new int[]{0x880808, 0xDC143C}),

    //Ranks for Tools
    STRANGE_TOOL(RankGroup.TOOL,"Strange", 0, ChatFormatting.GOLD),
    LORE_RELEVANT_TOOL(RankGroup.TOOL,"Lore Relevant", 128, ChatFormatting.GREEN),
    UwU_TOOL(RankGroup.TOOL,"UwU", 512, ChatFormatting.AQUA),
    MILLENNIUM_TOOL(RankGroup.TOOL,"Millennium", 1000, new int[]{0xFF3030, 0xFFD700, 0x30FF60, 0x30B0FF}, true),
    SERVER_CLEARING_TOOL(RankGroup.TOOL,"Server-Clearing", 2000, ChatFormatting.RED),
    APOSTATE_TOOL(RankGroup.TOOL,"Apostate", 4096, ChatFormatting.DARK_RED),
    PIRATES_OWN_TOOL(RankGroup.TOOL,"Pirate's Treasure", 6128, ChatFormatting.LIGHT_PURPLE),
    FORGOTTEN_TOOL(RankGroup.TOOL,"Forgone", 8128, new int[]{0xD60270,0x9B4F96, 0x0038A8}),
    BLAHAJ_TOOL(RankGroup.TOOL,"Blåhaj", 10240, new int[]{0x5BCEFA,0xF5A9B8, 0xFFFFFF}),;


    public enum RankGroup { WEAPON, TOOL }

    public final RankGroup group;
    public final String title;
    public final int killCount;
    public final int color;
    public final int[] gradient;
    public final boolean firework;

    StrangeRank(RankGroup group, String title, int killCount, int color, int[] gradient, boolean firework) {
        this.group = group;
        this.title = title;
        this.killCount = killCount;
        this.color = color;
        this.gradient = gradient;
        this.firework = firework;
    }

    StrangeRank(String title, int killCount, ChatFormatting formatting) {
        this(RankGroup.WEAPON, title, killCount, formatting.getColor(), null, false);
    }
    StrangeRank(String title, int killCount, int color) {
        this(RankGroup.WEAPON, title, killCount, color, null, false);
    }
    StrangeRank(String title, int killCount, int[] gradient) {
        this(RankGroup.WEAPON, title, killCount, gradient[0], gradient, false);
    }
    StrangeRank(String title, int killCount, int[] colors, boolean firework) {
        this(RankGroup.WEAPON, title, killCount, colors[0], colors, firework);
    }

    StrangeRank(RankGroup group, String title, int killCount, ChatFormatting formatting) {
        this(group, title, killCount, formatting.getColor(), null, false);
    }
    StrangeRank(RankGroup group, String title, int killCount, int color) {
        this(group, title, killCount, color, null, false);
    }
    StrangeRank(RankGroup group, String title, int killCount, int[] gradient) {
        this(group, title, killCount, gradient[0], gradient, false);
    }
    StrangeRank(RankGroup group, String title, int killCount, int[] colors, boolean firework) {
        this(group, title, killCount, colors[0], colors, firework);
    }

    public static StrangeRank forKills(int kills, RankGroup group) {
        StrangeRank result = null;
        StrangeRank first = null;
        for (StrangeRank r : values()) {
            if (r.group != group) continue;
            if (first == null) first = r;
            if (kills >= r.killCount) result = r;
        }
        return result != null ? result : first;
    }

    public MutableComponent style(String text) {
        if (gradient != null && firework) {
            return SimpleText.createFireworkText(text, gradient);
        }
        if (gradient != null) {
            return SimpleText.createMovingGradient(text, gradient);
        }
        return Component.literal(text).withStyle(s -> s.withColor(color).withItalic(false));
    }
}
