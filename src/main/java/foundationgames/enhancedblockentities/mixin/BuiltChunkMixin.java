package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.util.WorldUtil;
import foundationgames.enhancedblockentities.util.duck.ChunkRebuildTaskAccess;
import net.minecraft.client.render.chunk.ChunkRendererRegionBuilder;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk.Task;
import net.minecraft.util.math.ChunkSectionPos;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BuiltChunk.class})
public class BuiltChunkMixin implements ChunkRebuildTaskAccess {
   @Unique
   @Nullable
   private Runnable enhanced_bes$taskAfterRebuild = null;

   @Inject(
      method = {"createRebuildTask"},
      at = {@At("HEAD")},
      require = 0
   )
   private void enhanced_bes$addPostRebuildTask(ChunkRendererRegionBuilder cache, CallbackInfoReturnable<Task> cir) {
      this.enhanced_bes$claimPendingTasks();
   }

   @Unique
   private void enhanced_bes$claimPendingTasks() {
      if (!WorldUtil.CHUNK_UPDATE_TASKS.isEmpty()) {
         BuiltChunk self = (BuiltChunk)(Object)this;
         ChunkSectionPos pos = ChunkSectionPos.from(self.getOrigin());
         if (WorldUtil.CHUNK_UPDATE_TASKS.containsKey(pos)) {
            this.enhanced_bes$setTaskAfterRebuild(WorldUtil.CHUNK_UPDATE_TASKS.remove(pos));
         }
      }
   }

   @Override
   public Runnable enhanced_bes$getTaskAfterRebuild() {
      return this.enhanced_bes$taskAfterRebuild;
   }

   @Override
   public void enhanced_bes$setTaskAfterRebuild(Runnable task) {
      this.enhanced_bes$taskAfterRebuild = task;
   }
}
