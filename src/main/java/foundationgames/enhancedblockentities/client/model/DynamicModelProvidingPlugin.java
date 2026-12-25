package foundationgames.enhancedblockentities.client.model;

import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class DynamicModelProvidingPlugin {
    private static final Map<Identifier, Supplier<DynamicUnbakedModel>> PROVIDERS = new HashMap<>();

    static {
        CustomUnbakedBlockStateModel.register(DynamicUnbakedModel.Unbaked.TYPE_ID, DynamicUnbakedModel.Unbaked.CODEC);
    }

    private DynamicModelProvidingPlugin() {
    }

    public static void register(Identifier id, Supplier<DynamicUnbakedModel> model) {
        PROVIDERS.put(id, model);
    }

    public static @Nullable DynamicUnbakedModel get(Identifier id) {
        var provider = PROVIDERS.get(id);
        return provider != null ? provider.get() : null;
    }
}
