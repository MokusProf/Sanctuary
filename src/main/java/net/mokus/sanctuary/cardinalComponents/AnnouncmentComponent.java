package net.mokus.sanctuary.cardinalComponents;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.ladysnake.cca.api.v3.component.Component;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;


public class AnnouncmentComponent implements Component, AutoSyncedComponent {
    private final Player player;

    private boolean announcements = true;

    public AnnouncmentComponent(Player player) {
        this.player = player;
    }

    @Override
    public void readData(ValueInput readView) {
        this.announcements = readView.getBooleanOr("announcements",true);
    }

    @Override
    public void writeData(ValueOutput writeView) {
        writeView.putBoolean("announcements",this.announcements);
    }

    public boolean hasAnnouncements() {
        return announcements;
    }

    public void setAnnouncements(boolean announcements) {
        this.announcements = announcements;
        SanctuaryCComponents.KILLSTREAK.sync(this.player);
    }
}
