package foundationgames.enhancedblockentities.util.hacks;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.util.Optional;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImage.Format;
import org.jetbrains.annotations.Nullable;

public enum TextureHacks {
   ;

   public static Optional<byte[]> cropImage(@Nullable InputStream image, float u0, float v0, float u1, float v1) throws IOException {
      byte[] r = new byte[0];
      if (image != null) {
         try {
            NativeImage src = NativeImage.read(Format.RGBA, image);
            int w = src.getWidth();
            int h = src.getHeight();
            int x = (int)Math.floor(u0 * w);
            int y = (int)Math.floor(v0 * h);
            int sw = (int)Math.floor((u1 - u0) * w);
            int sh = (int)Math.floor((v1 - v0) * h);
            NativeImage prod = new NativeImage(src.getFormat(), sw, sh, false);

            for (int u = 0; u < sw; u++) {
               for (int v = 0; v < sh; v++) {
                  prod.setColorArgb(u, v, src.getColorArgb(x + u, y + v));
               }
            }

            src.close();

            try (
               ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
               WritableByteChannel writableByteChannel = Channels.newChannel(byteArrayOutputStream);
            ) {
               if (!prod.write(writableByteChannel)) {
                  throw new IOException("Could not write cropped image to byte array");
               }

               r = byteArrayOutputStream.toByteArray();
            }

            prod.close();
         } catch (IllegalArgumentException var22) {
            return Optional.empty();
         }
      }

      return Optional.of(r);
   }
}
