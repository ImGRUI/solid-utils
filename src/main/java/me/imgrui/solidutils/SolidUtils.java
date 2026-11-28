package me.imgrui.solidutils;

import com.mojang.blaze3d.platform.InputConstants;
import me.imgrui.solidutils.config.SolidUtilsConfig;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.minecraft.world.level.border.WorldBorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SolidUtils implements ModInitializer {
	public static final String MOD_ID = "solid-utils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static Minecraft mc = Minecraft.getInstance();
	public static final SystemToast.SystemToastId TOAST_ID = new SystemToast.SystemToastId(5000);

	public static double currentLarp = -1;
	public static double currentSize = -1;

	public static boolean borderLoaded = false;

	KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("solid-utils","keybinds"));
	KeyMapping toggleVsync = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.solid-utils.toggleVsync", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY));
	KeyMapping disconnect = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.solid-utils.disconnect", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY));

	@Override
	public void onInitialize() {
		if (mc.getGameProfile().name().equals("SolidLeader")) {
			LOGGER.error("Я в твоих стенах");
		} else {
			LOGGER.info("[Solid Utils] Loading Solid Utils");
		}
		CustomSounds.initialize();
		SolidUtilsConfig.CONFIG.load();
		DebugScreenEntries.register(id("world_border"), new SolidUtilsDebugScreenEntry());
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			if (toggleVsync.consumeClick()) {
				mc.options.enableVsync().set(!mc.options.enableVsync().get());
				mc.options.save();
				mc.invalidateSurfaceConfiguration();
			}
			if (disconnect.consumeClick()) {
				if (mc.level == null) return;
				mc.disconnectFromWorld(Component.empty());
			}
		});
		ClientTickEvents.START_LEVEL_TICK.register(level -> {
			if (borderLoaded) {
				WorldBorder worldBorder = level.getWorldBorder();
				if (currentSize == -1) currentSize = worldBorder.getSize();
				if (currentLarp == -1) currentLarp = worldBorder.getLerpTarget();
				if (worldBorder.getLerpTarget() != worldBorder.getSize() && worldBorder.getLerpTarget() != currentLarp) {
					if (SolidUtilsConfig.config().borderCheckDynamic) {
						mc.execute(() -> mc.gui.toastManager().addToast(new SystemToast(TOAST_ID, Component.translatable("solid-utils.notification.borderChanging"), Component.literal((int) worldBorder.getSize() / 2 + " -> " + (int) worldBorder.getLerpTarget() / 2))));
						playBorderChanged();
					}
					currentLarp = worldBorder.getLerpTarget();
					BorderInfo.update(currentLarp);
					BorderInfo.load(false);
				}
				if (worldBorder.getSize() != currentSize && worldBorder.getLerpTarget() != currentLarp) {
					double newSize = worldBorder.getSize();
					if (SolidUtilsConfig.config().borderCheckDynamic) {
						mc.execute(() -> mc.gui.toastManager().addToast(new SystemToast(TOAST_ID, Component.translatable("solid-utils.notification.borderChanged"), Component.literal((int) currentSize / 2 + " -> " + (int) newSize / 2))));
						playBorderChanged();
					}
					// Оно и без этого работает как-то я так и не понял как но допустим пусть будет
					currentLarp = worldBorder.getLerpTarget();
					BorderInfo.update(newSize);
					BorderInfo.load(false);
				}
				currentSize = worldBorder.getSize();
			}
		});
	}

	public static void playBorderChanged() {
		mc.player.playSound(CustomSounds.BORDER_CHANGED, SolidUtilsConfig.config().borderNotificationVolume, 1f);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
