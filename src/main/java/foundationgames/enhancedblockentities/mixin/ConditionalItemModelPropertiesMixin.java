package foundationgames.enhancedblockentities.mixin;

import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import org.spongepowered.asm.mixin.Mixin;
//? if >= 26.4 {
import com.mojang.serialization.MapCodec;
import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.client.model.item.EBEIsChristmasProperty;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@Mixin(ConditionalItemModelProperties.class)
public class ConditionalItemModelPropertiesMixin {
//? if >= 26.4 {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void enhanced_bes$registerChristmasProperty(WritableRegistry<MapCodec<? extends ConditionalItemModelProperty>> registry, CallbackInfo ci) {
        Registry.register(registry, Identifier.fromNamespaceAndPath(EnhancedBlockEntities.NAMESPACE, "ebe_is_christmas"), EBEIsChristmasProperty.CODEC);
    }
//?}
}
