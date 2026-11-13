package me.imgrui.solidutils;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SolidUtils implements ModInitializer {
	public static final String MOD_ID = "solid-utils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static Minecraft mc = Minecraft.getInstance();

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
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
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
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
