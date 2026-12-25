package foundationgames.enhancedblockentities.client.model;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class DynamicModelProvidingPlugin {
   private static final Map<Identifier, Supplier<DynamicUnbakedModel>> PROVIDERS = new HashMap<>();

   private DynamicModelProvidingPlugin() {
   }

   public static void register(Identifier id, Supplier<DynamicUnbakedModel> model) {
      PROVIDERS.put(id, model);
   }

   @Nullable
   public static DynamicUnbakedModel get(Identifier id) {
      Supplier<DynamicUnbakedModel> provider = PROVIDERS.get(id);
      return provider != null ? provider.get() : null;
   }

   static {
      CustomUnbakedBlockStateModel.register(DynamicUnbakedModel.Unbaked.TYPE_ID, DynamicUnbakedModel.Unbaked.CODEC);
   }
}
