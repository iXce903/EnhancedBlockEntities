package foundationgames.enhancedblockentities.client.model;

import com.mojang.serialization.MapCodec;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.cuboid.MissingCuboidModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;

public class DynamicUnbakedModel {
    private final Identifier[] models;
    private final ModelSelector selector;
    private final DynamicModelEffects effects;

    public DynamicUnbakedModel(Identifier[] models, ModelSelector selector, DynamicModelEffects effects) {
        this.models = models;
        this.selector = selector;
        this.effects = effects;
    }

    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        for (Identifier modelId : models) {
            if (modelId == null) continue;
            resolver.markDependency(modelId);
        }
    }

    public BlockStateModel bake(ModelBaker baker, ModelState settings) {
        BlockStateModelPart[] baked = new BlockStateModelPart[models.length];
        for (int i = 0; i < models.length; i++) {
            baked[i] = models[i] != null ? SimpleModelWrapper.bake(baker, models[i], settings) : null;
        }
        return new DynamicBakedModel(baked, selector, effects);
    }

    static Identifier missingModelLocation() {
        return MissingCuboidModel.LOCATION;
    }

    public record Unbaked(Variant variant) implements CustomUnbakedBlockStateModel {
        public static final Identifier TYPE_ID = EBEUtil.id("dynamic");
        public static final MapCodec<Unbaked> CODEC = Variant.MAP_CODEC.xmap(Unbaked::new, Unbaked::variant);

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return CODEC;
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            var model = DynamicModelProvidingPlugin.get(variant.modelLocation());

            if (model != null) {
                model.resolveDependencies(resolver);
            } else {
                resolver.markDependency(missingModelLocation());
            }
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            var model = DynamicModelProvidingPlugin.get(variant.modelLocation());
            var settings = variant.modelState().asModelState();

            if (model == null) {
                return new SingleVariant(SimpleModelWrapper.bake(baker, missingModelLocation(), settings));
            }

            return model.bake(baker, settings);
        }
    }
}
