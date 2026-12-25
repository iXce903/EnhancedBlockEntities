package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.EnhancedBlockEntityRegistry;
import foundationgames.enhancedblockentities.client.render.gui.SignGuiElementRenderer;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.render.block.BlockModels;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SignEditScreen.class})
public class SignEditScreenMixin {
   private static final float SIGN_SCALE = 93.75F;

   @Inject(
      method = {"renderSignBackground"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void enhanced_bes$renderBakedModelSign(DrawContext context, CallbackInfo ci) {
      BlockState state = ((SignEditScreen)(Object)this).blockEntity.getCachedState();
      boolean enhanceSigns = EnhancedBlockEntities.CONFIG.renderEnhancedSigns;
      if (EnhancedBlockEntityRegistry.BLOCKS.contains(state.getBlock())) {
         if (enhanceSigns) {
            BlockModels models = MinecraftClient.getInstance().getBakedModelManager().getBlockModels();
            float up = 0.0F;
            if (state.contains(Properties.HORIZONTAL_FACING)) {
               state = (BlockState)state.with(Properties.HORIZONTAL_FACING, Direction.SOUTH);
               up += 0.3125F;
            } else if (state.contains(Properties.ROTATION)) {
               state = (BlockState)state.with(Properties.ROTATION, 0);
            }

            BlockStateModel signModel = models.getModel(state);
            int centerX = ((SignEditScreen)(Object)this).width / 2;
            context.state.addSpecialElement(new SignGuiElementRenderer.State(signModel, state, up, centerX - 48, 66, centerX + 48, 168, 93.75F, null));
            ci.cancel();
         }
      }
   }
}
