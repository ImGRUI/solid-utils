package me.imgrui.solidutils;

import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public class SolidUtilsDebugScreenEntry implements DebugScreenEntry {
    @Override
    public void display(DebugScreenDisplayer lines, @Nullable Level level, @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
        if (level == null) return;
        WorldBorder worldBorder = level.getWorldBorder();
        double center_x = worldBorder.getCenterX();
        double center_z = worldBorder.getCenterZ();
        double size = worldBorder.getSize();
        double radius = worldBorder.getSize() / 2;
        lines.addToGroup(SolidUtils.id("border_info"), "§5World Border info");
        lines.addToGroup(SolidUtils.id("border_info"), String.format("Center X: %.1f, Center Z: %.1f", center_x, center_z));
        lines.addToGroup(SolidUtils.id("border_info"), String.format("Radius: %.1f (Size: %.1f)", radius, size));
        lines.addToGroup(SolidUtils.id("border_info"), String.format("North (-Z): %.1f", center_z - radius));
        lines.addToGroup(SolidUtils.id("border_info"), String.format("South (+Z): %.1f", center_z + radius));
        lines.addToGroup(SolidUtils.id("border_info"), String.format("West (-X): %.1f", center_x - radius));
        lines.addToGroup(SolidUtils.id("border_info"), String.format("East (+X): %.1f", center_x + radius));
    }
}
