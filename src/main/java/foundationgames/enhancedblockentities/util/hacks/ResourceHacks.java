package foundationgames.enhancedblockentities.util.hacks;

import foundationgames.enhancedblockentities.client.resource.EBEPack;
import java.io.IOException;
import java.io.InputStream;
import java.util.NoSuchElementException;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public enum ResourceHacks {
   ;

   private static void cropAndPutTexture(Identifier source, Identifier result, ResourceManager manager, EBEPack pack, float u0, float v0, float u1, float v1) throws IOException {
      InputStream image;
      try {
         image = ((Resource)manager.getResource(source).orElseThrow()).getInputStream();
      } catch (NoSuchElementException | IOException var10) {
         return;
      }

      if (image != null) {
         TextureHacks.cropImage(image, u0, v0, u1, v1).ifPresent(imgBytes -> pack.addResource(result, imgBytes));
         image.close();
      }
   }

   public static void addChestParticleTexture(String chestName, String chestTexture, ResourceManager manager, EBEPack pack) throws IOException {
      cropAndPutTexture(
         Identifier.of("textures/" + chestTexture + ".png"),
         Identifier.of("textures/block/" + chestName + "_particle.png"),
         manager,
         pack,
         0.65625F,
         0.515625F,
         0.90625F,
         0.765625F
      );
   }

   public static void addBedParticleTexture(String bedColor, String bedTexture, ResourceManager manager, EBEPack pack) throws IOException {
      cropAndPutTexture(
         Identifier.of("textures/" + bedTexture + ".png"),
         Identifier.of("textures/block/" + bedColor + "_bed_particle.png"),
         manager,
         pack,
         0.28125F,
         0.09375F,
         0.53125F,
         0.34375F
      );
   }

   public static void addSignParticleTexture(String signType, String signTexture, ResourceManager manager, EBEPack pack) throws IOException {
      cropAndPutTexture(
         Identifier.of("textures/" + signTexture + ".png"),
         Identifier.of("textures/block/" + signType + "_sign_particle.png"),
         manager,
         pack,
         0.0F,
         0.09375F,
         0.25F,
         0.59375F
      );
   }
}
