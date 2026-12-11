package net.mokus.sanctuary.util;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.mokus.sanctuary.cardinalComponents.AnnouncmentComponent;
import net.mokus.sanctuary.cardinalComponents.SanctuaryCComponents;

public class SanctuaryCommands {

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("strange_announcements")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            AnnouncmentComponent component = SanctuaryCComponents.ANNOUNCEMENT.get(player);

                            boolean enabled = !component.hasAnnouncements();
                            component.setAnnouncements(enabled);

                            ctx.getSource().sendSuccess(() -> Component.literal("Announcements ")
                                    .append(Component.literal(enabled ? "enabled" : "disabled")), false);
                            return 1;
                        })));
    }
}
