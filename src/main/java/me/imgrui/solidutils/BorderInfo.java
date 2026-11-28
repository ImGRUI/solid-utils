package me.imgrui.solidutils;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.cortex.voxy.commonImpl.WorldIdentifier;
import me.imgrui.solidutils.config.SolidUtilsConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static me.imgrui.solidutils.SolidUtils.*;

public class BorderInfo {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).excludeFieldsWithModifiers(Modifier.PRIVATE).create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("solid-utils").resolve("borders");

    public static double size = -1;

    public static void update(double borderSize) {
        BorderInfo.size = borderSize;
    }

    public static void load(boolean shouldCheck) {
        BorderInfo info;
        double localSize = size;
        if (shouldCheck && SolidUtilsConfig.config().borderCheckOnJoin) {
            Path path = getPath();
            if (Files.exists(path)) {
                try (FileReader reader = new FileReader(path.toFile())) {
                    BorderInfo oldInfo = GSON.fromJson(reader, BorderInfo.class);
                    if (localSize != oldInfo.getSize()) {
                        double oldSize = oldInfo.getSize();
                        mc.execute(() -> mc.gui.toastManager().addToast(new SystemToast(TOAST_ID, Component.translatable("solid-utils.notification.borderChanged"), Component.literal((int) oldSize / 2 + " -> " + (int) localSize / 2))));
                        SolidUtils.playBorderChanged();
                    }
                } catch (Exception e) {
                    LOGGER.error("Привет Солид тут ошибка", e);
                }
            }
        }

        info = new BorderInfo();
        size = localSize;

        try {
            info.write();
        } catch (IOException e) {
            throw new RuntimeException("Ого ошибка", e);
        }
    }

    private static Path getPath() {
        if (mc.level == null) throw new RuntimeException();
        Path finalPath = PATH;
        String worldId = WorldIdentifier.getWorldId(WorldIdentifier.of(mc.level));
        var singleplayerServer = mc.getSingleplayerServer();
        if (singleplayerServer != null) {
            finalPath = PATH.resolve(singleplayerServer.getWorldData().getLevelName().replace(":","_"));
        } else {
            if (mc.player != null && mc.player.connection.getServerData() != null) {
                String ip = mc.player.connection.getServerData().ip.replace(":","_");
                finalPath = PATH.resolve(ip);
            }
        }
        return finalPath.resolve(worldId + ".json");
    }

    private void write() throws IOException {
        Path path = getPath().getParent();
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        Files.writeString(getPath(), GSON.toJson(this));
    }

    public double getSize() {
        return size;
    }
}
