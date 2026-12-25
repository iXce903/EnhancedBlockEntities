package foundationgames.enhancedblockentities.client.resource.template;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class TemplateLoader {
   private final Map<String, String> loadedTemplates = new HashMap<>();

   public String getOrLoadRaw(String path) throws IOException {
      if (this.loadedTemplates.containsKey(path)) {
         return this.loadedTemplates.get(path);
      } else {
         String var4;
         try (InputStream in = TemplateLoader.class.getResourceAsStream("/templates/" + path)) {
            if (in == null) {
               throw new IOException("Missing Enhanced Block Entities template: " + path);
            }

            String templateRaw = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            this.loadedTemplates.put(path, templateRaw);
            var4 = templateRaw;
         }

         return var4;
      }
   }
}
