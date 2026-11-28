package me.imgrui.solidutils.mixin;

import me.imgrui.solidutils.BorderInfo;
import me.imgrui.solidutils.SolidUtils;
import me.imgrui.solidutils.config.SolidUtilsConfig;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static me.imgrui.solidutils.SolidUtils.mc;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "handleInitializeBorder", at = @At("TAIL"))
    private void solid$border(ClientboundInitializeBorderPacket packet, CallbackInfo ci) {
        if (!SolidUtilsConfig.config().borderCheckEnabled) return;
        if (mc.player.connection.getServerData() != null) {
            String serverIp = mc.player.connection.getServerData().ip;
            boolean contains = SolidUtilsConfig.config().borderCheckList.contains(serverIp);
            if (SolidUtilsConfig.config().borderCheckListType == SolidUtilsConfig.borderCheckListTypeEnum.BLACKLIST) {
                if (contains) return;
            } else if (SolidUtilsConfig.config().borderCheckListType == SolidUtilsConfig.borderCheckListTypeEnum.WHITELIST) {
                if (!contains) return;
            }
        }
        WorldBorder worldBorder = mc.level.getWorldBorder();
        BorderInfo.update(worldBorder.getSize());
        BorderInfo.load(true);
        SolidUtils.borderLoaded = true;
    }

    @Inject(method = "startWaitingForNewLevel", at = @At("TAIL"))
    private void solid$clearBorder(LocalPlayer player, ClientLevel level, LevelLoadingScreen.Reason reason, CallbackInfo ci) {
        SolidUtils.currentLarp = -1;
        SolidUtils.currentSize = -1;
        SolidUtils.borderLoaded = false;
    }
}
