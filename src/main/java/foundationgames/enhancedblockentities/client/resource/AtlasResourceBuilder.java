package foundationgames.enhancedblockentities.client.resource;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.texture.atlas.AtlasSource;
import net.minecraft.client.texture.atlas.AtlasSourceManager;

public class AtlasResourceBuilder {
   private static final Gson GSON = new Gson();
   private final List<AtlasSource> sources = new ArrayList<>();

   public void put(AtlasSource source) {
      this.sources.add(source);
   }

   public byte[] toBytes() {
      return GSON.toJson((JsonElement)AtlasSourceManager.LIST_CODEC.encode(this.sources, JsonOps.INSTANCE, new JsonObject()).getOrThrow())
         .getBytes(StandardCharsets.UTF_8);
   }
}
