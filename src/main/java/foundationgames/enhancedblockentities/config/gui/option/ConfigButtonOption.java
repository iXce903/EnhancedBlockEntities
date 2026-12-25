package foundationgames.enhancedblockentities.config.gui.option;

import com.mojang.serialization.Codec;
import foundationgames.enhancedblockentities.config.gui.screen.EBEConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class ConfigButtonOption {
    public static OptionInstance<?> getOption(Screen parent) {
        return new OptionInstance<>(
            "option.ebe.config",
            OptionInstance.noTooltip(),
            (title, object) -> title,
            new ConfigButtonCallbacks<>(parent),
            Optional.empty(),
            value -> {
            }
        );
    }

    private record ConfigButtonCallbacks<T>(Screen parent) implements OptionInstance.ValueSet<T> {
//? if < 26.2 {
        /*@Override
        public Function<OptionInstance<T>, AbstractWidget> createButton(OptionInstance.TooltipSupplier<T> tooltipFactory, Options gameOptions, int x, int y, int width, Consumer<T> changed) {
            return (option) -> this.createConfigButton(x, y, width);
        }
*///?}
//? if >= 26.2 && < 26.4 {
        /*@Override
        public Function<OptionInstance<T>, AbstractWidget> createButton(OptionInstance.TooltipSupplier<T> tooltipFactory, Options gameOptions, int x, int y, int width, OptionInstance.ValueUpdateListener<? super T> changed) {
            return (option) -> this.createConfigButton(x, y, width);
        }
*///?}
//? if >= 26.4 {
        @Override
        public OptionInstance.ButtonFactory<T> buttonFactory() {
            return (option, tooltipFactory, gameOptions, x, y, width, changed) -> this.createConfigButton(x, y, width);
        }
//?}

        private AbstractWidget createConfigButton(int x, int y, int width) {
            return Button.builder(Component.translatable("option.ebe.config"), b -> {
//? if < 26.2 {
                /*Minecraft.getInstance().setScreen(new EBEConfigScreen(parent));
*///?}
//? if >= 26.2 {
                Minecraft.getInstance().setScreenAndShow(new EBEConfigScreen(parent));
//?}
            }).bounds(x, y, width, 20).build();
        }

        @Override
        public Optional<T> validateValue(T value) {
            return Optional.empty();
        }

        @Override
        public Codec<T> codec() {
            return null;
        }
    }
}
