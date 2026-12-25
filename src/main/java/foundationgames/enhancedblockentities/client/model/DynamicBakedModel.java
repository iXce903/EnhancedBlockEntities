package foundationgames.enhancedblockentities.client.model;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class DynamicBakedModel implements BlockStateModel, FabricBlockStateModel {
    private final BlockStateModelPart[] models;
    private final ModelSelector selector;
    private final DynamicModelEffects effects;

    private final ThreadLocal<int[]> activeModelIndices;

    private final int materialFlags;

    public DynamicBakedModel(BlockStateModelPart[] models, ModelSelector selector, DynamicModelEffects effects) {
        this.models = new BlockStateModelPart[models.length];
        for (int i = 0; i < models.length; i++) {
            this.models[i] = models[i] != null ? new EffectPart(models[i], effects) : null;
        }

        this.selector = selector;
        this.effects = effects;

        this.activeModelIndices = ThreadLocal.withInitial(() -> new int[selector.displayedModelCount]);

        int flags = 0;
        for (var model : this.models) {
            if (model != null) flags |= model.materialFlags();
        }
        this.materialFlags = flags;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter view, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
        var indices = this.activeModelIndices.get();

        getSelector().writeModelIndices(view, state, pos, () -> random, indices);

        for (int modelIndex : indices) {
            if (modelIndex < 0 || modelIndex >= this.models.length) continue;

            var model = this.models[modelIndex];
            if (model != null) model.emitQuads(emitter, cullTest);
        }
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        var model = this.models[getSelector().getParticleModelIndex()];
        if (model != null) parts.add(model);
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.models[getSelector().getParticleModelIndex()].particleMaterial();
    }

    @Override
    public int materialFlags() {
        return this.materialFlags;
    }

    public BlockStateModelPart[] getModels() {
        return models;
    }

    public ModelSelector getSelector() {
        return selector;
    }

    public DynamicModelEffects getEffects() {
        return effects;
    }

    private record EffectPart(BlockStateModelPart delegate, DynamicModelEffects effects) implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(@Nullable Direction face) {
            return delegate.getQuads(face);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return effects.ambientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return delegate.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return delegate.materialFlags();
        }
    }
}
