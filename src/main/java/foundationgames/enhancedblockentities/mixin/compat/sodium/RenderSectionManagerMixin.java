package foundationgames.enhancedblockentities.mixin.compat.sodium;

import foundationgames.enhancedblockentities.util.ExecutableRunnableHashSet;
import foundationgames.enhancedblockentities.util.WorldUtil;
import foundationgames.enhancedblockentities.util.duck.ChunkRebuildTaskAccess;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.UploadResourceBudget;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkJobCollector;
import net.minecraft.util.math.ChunkSectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
   value = {RenderSectionManager.class},
   remap = false
)
public class RenderSectionManagerMixin {
   @Inject(
      method = {"submitSectionTask(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/executor/ChunkJobCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/RenderSection;ILnet/caffeinemc/mods/sodium/client/render/chunk/compile/estimation/UploadResourceBudget;Z)V"},
      at = {@At("HEAD")},
      require = 0
   )
   private void enhanced_bes$compat_sodium$cacheUpdatingChunk(
      ChunkJobCollector collector, RenderSection section, int updateType, UploadResourceBudget budget, boolean deferred, CallbackInfo ci
   ) {
      enhanced_bes$compat_sodium$cacheUpdatingChunk0(section);
   }

   @Unique
   private static void enhanced_bes$compat_sodium$cacheUpdatingChunk0(RenderSection section) {
      if (!WorldUtil.CHUNK_UPDATE_TASKS.isEmpty()) {
         ChunkSectionPos pos = ChunkSectionPos.from(section.getChunkX(), section.getChunkY(), section.getChunkZ());
         if (WorldUtil.CHUNK_UPDATE_TASKS.containsKey(pos)) {
            ExecutableRunnableHashSet task = WorldUtil.CHUNK_UPDATE_TASKS.remove(pos);
            ((ChunkRebuildTaskAccess)section).enhanced_bes$setTaskAfterRebuild(task);
         }
      }
   }
}
