package foundationgames.enhancedblockentities.client.model;

import com.mojang.serialization.MapCodec;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.GeometryBakedModel;
import net.minecraft.client.render.model.MissingModel;
import net.minecraft.client.render.model.ModelBakeSettings;
import net.minecraft.client.render.model.SimpleBlockStateModel;
import net.minecraft.client.render.model.ResolvableModel.Resolver;
import net.minecraft.client.render.model.json.ModelVariant;
import net.minecraft.util.Identifier;

public class DynamicUnbakedModel {
   private final Identifier[] models;
   private final ModelSelector selector;
   private final DynamicModelEffects effects;

   public DynamicUnbakedModel(Identifier[] models, ModelSelector selector, DynamicModelEffects effects) {
      this.models = models;
      this.selector = selector;
      this.effects = effects;
   }

   public void resolveDependencies(Resolver resolver) {
      for (Identifier modelId : this.models) {
         if (modelId != null) {
            resolver.markDependency(modelId);
         }
      }
   }

   public BlockStateModel bake(Baker baker, ModelBakeSettings settings) {
      BlockModelPart[] baked = new BlockModelPart[this.models.length];

      for (int i = 0; i < this.models.length; i++) {
         baked[i] = this.models[i] != null ? GeometryBakedModel.create(baker, this.models[i], settings) : null;
      }

      return new DynamicBakedModel(baked, this.selector, this.effects);
   }

   static Identifier missingModelLocation() {
      return MissingModel.ID;
   }

   public record Unbaked(ModelVariant variant) implements CustomUnbakedBlockStateModel {
      public static final Identifier TYPE_ID = EBEUtil.id("dynamic");
      public static final MapCodec<DynamicUnbakedModel.Unbaked> CODEC = ModelVariant.MAP_CODEC
         .xmap(DynamicUnbakedModel.Unbaked::new, DynamicUnbakedModel.Unbaked::variant);

      public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
         return CODEC;
      }

      public void resolve(Resolver resolver) {
         DynamicUnbakedModel model = DynamicModelProvidingPlugin.get(this.variant.modelId());
         if (model != null) {
            model.resolveDependencies(resolver);
         } else {
            resolver.markDependency(DynamicUnbakedModel.missingModelLocation());
         }
      }

      public BlockStateModel bake(Baker baker) {
         DynamicUnbakedModel model = DynamicModelProvidingPlugin.get(this.variant.modelId());
         ModelBakeSettings settings = this.variant.modelState().asModelBakeSettings();
         return (BlockStateModel)(model == null
            ? new SimpleBlockStateModel(GeometryBakedModel.create(baker, DynamicUnbakedModel.missingModelLocation(), settings))
            : model.bake(baker, settings));
      }
   }
}
