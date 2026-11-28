package me.imgrui.solidutils.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import dev.isxander.yacl3.gui.controllers.cycling.EnumController;
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController;
import dev.isxander.yacl3.gui.controllers.string.number.FloatFieldController;
import dev.isxander.yacl3.platform.YACLPlatform;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class SolidUtilsConfig {
    public static final ConfigClassHandler<SolidUtilsConfig> CONFIG = ConfigClassHandler.createBuilder(SolidUtilsConfig.class)
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(YACLPlatform.getConfigDir().resolve("solid-utils.json"))
                    .build())
            .build();

    @SerialEntry
    public boolean borderCheckEnabled = true;

    @SerialEntry
    public boolean borderCheckOnJoin = true;

    @SerialEntry
    public boolean borderCheckDynamic = true;

    @SerialEntry
    public borderCheckListTypeEnum borderCheckListType = borderCheckListTypeEnum.OFF;

    public enum borderCheckListTypeEnum {
        WHITELIST,
        BLACKLIST,
        OFF
    }

    @SerialEntry
    public List<String> borderCheckList = new ArrayList<>();

    public float borderNotificationVolume = 0.2f;

    public static Screen createScreen(Screen parent) {
        return YetAnotherConfigLib.create(CONFIG, (defaults, config, builder) -> builder
                .title(Component.translatable("key.category.solid-utils.keybinds"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("solid-utils.category.border"))
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("solid-utils.category.border.enabled"))
                                .description(OptionDescription.of(Component.translatable("solid-utils.category.border.enabled.description")))
                                .binding(defaults.borderCheckEnabled, () -> config.borderCheckEnabled, (value) -> config.borderCheckEnabled = value)
                                .controller(TickBoxControllerBuilder::create)
                                .build()
                        )
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("solid-utils.category.border.onJoin"))
                                .binding(defaults.borderCheckOnJoin, () -> config.borderCheckOnJoin, (value) -> config.borderCheckOnJoin = value)
                                .controller(TickBoxControllerBuilder::create)
                                .build()
                        )
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("solid-utils.category.border.dynamic"))
                                .binding(defaults.borderCheckDynamic, () -> config.borderCheckDynamic, (value) -> config.borderCheckDynamic = value)
                                .controller(TickBoxControllerBuilder::create)
                                .build()
                        )
                        .option(Option.<SolidUtilsConfig.borderCheckListTypeEnum>createBuilder()
                                .name(Component.translatable("solid-utils.category.border.listType"))
                                .binding(defaults.borderCheckListType, () -> config.borderCheckListType, (value) -> config.borderCheckListType = value)
                                .customController(opt -> new EnumController<>(opt, SolidUtilsConfig.borderCheckListTypeEnum.class))
                                .build()
                        )
                        .group(ListOption.<String>createBuilder()
                                .name(Component.translatable("solid-utils.category.border.list"))
                                .binding(defaults.borderCheckList, () -> config.borderCheckList, (value) -> config.borderCheckList = value)
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build()
                        )
                        .option(Option.<Float>createBuilder()
                                .name(Component.translatable("solid-utils.category.border.notificationVolume"))
                                .binding(defaults.borderNotificationVolume, () -> config.borderNotificationVolume, (value) -> config.borderNotificationVolume = value)
                                .customController(FloatFieldController::new)
                                .build()
                        )
                        .build())
        ).generateScreen(parent);
    }

    public static SolidUtilsConfig config() {
        return CONFIG.instance();
    }
}
