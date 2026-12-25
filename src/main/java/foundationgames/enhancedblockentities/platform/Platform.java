package foundationgames.enhancedblockentities.platform;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;

public enum Platform {;
    public static Path getGameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    public static Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static List<Path> getModRootPaths(String modId) {
        return FabricLoader.getInstance().getModContainer(modId)
                .map(ModContainer::getRootPaths).orElse(List.of());
    }

    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @SuppressWarnings("unchecked")
    public static <T> void forEachApiEntrypoint(String key, Class<T> type, BiConsumer<String, T> action) {
        for (var container : FabricLoader.getInstance().getEntrypointContainers(key, type)) {
            action.accept(container.getProvider().getMetadata().getId(), container.getEntrypoint());
        }
    }
}
