package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.util.WorldUtil;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({DecoratedPotBlockEntity.class})
public class DecoratedPotBlockEntityMixin implements AppearanceStateHolder {
   @Unique
   private int enhanced_bes$modelState = 0;
   @Unique
   private int enhanced_bes$renderState = 0;

   @Inject(
      method = {"readData"},
      at = {@At("TAIL")}
   )
   private void enhanced_bes$updateChunkOnPatternsLoaded(ReadView input, CallbackInfo ci) {
      DecoratedPotBlockEntity self = (DecoratedPotBlockEntity)(Object)this;
      if (self.getWorld() != null && self.getWorld().isClient()) {
         WorldUtil.rebuildChunk(self.getWorld(), self.getPos());
      }
   }

   @Inject(
      method = {"onSyncedBlockEvent"},
      at = {@At(
         value = "RETURN",
         shift = Shift.BEFORE,
         ordinal = 0
      )}
   )
   private void enhanced_bes$updateOnWobble(int type, int data, CallbackInfoReturnable<Boolean> cir) {
      DecoratedPotBlockEntity self = (DecoratedPotBlockEntity)(Object)this;
      World world = self.getWorld();
      if (self.lastWobbleType != null) {
         this.updateAppearanceState(1, world, self.getPos());
         WorldUtil.scheduleTimed(world, self.lastWobbleTime + self.lastWobbleType.lengthInTicks, () -> {
            if (self.getWorld().getTime() >= self.lastWobbleTime + self.lastWobbleType.lengthInTicks) {
               this.updateAppearanceState(0, world, self.getPos());
            }
         });
      }
   }

   @Override
   public int getModelState() {
      return this.enhanced_bes$modelState;
   }

   @Override
   public void setModelState(int state) {
      this.enhanced_bes$modelState = state;
   }

   @Override
   public int getRenderState() {
      return this.enhanced_bes$renderState;
   }

   @Override
   public void setRenderState(int state) {
      this.enhanced_bes$renderState = state;
   }
}
