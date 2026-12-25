package foundationgames.enhancedblockentities;

import foundationgames.enhancedblockentities.client.model.ModelIdentifiers;
import foundationgames.enhancedblockentities.client.model.item.EBEIsChristmasProperty;
import foundationgames.enhancedblockentities.event.EBEEvents;
import foundationgames.enhancedblockentities.client.resource.template.TemplateLoader;
import foundationgames.enhancedblockentities.config.EBEConfig;
import foundationgames.enhancedblockentities.util.EBEUtil;
import foundationgames.enhancedblockentities.util.ResourceUtil;
import foundationgames.enhancedblockentities.util.WorldUtil;

import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import foundationgames.enhancedblockentities.client.render.gui.SignGuiElementRenderer;
import foundationgames.enhancedblockentities.platform.Platform;
import net.minecraft.client.Minecraft;
//? if < 26.4 {
/*import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
*///?}
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Consumer;

public final class EnhancedBlockEntities implements net.fabricmc.api.ClientModInitializer {
    public static final String ID = "enhancedblockentities";
    public static final String NAMESPACE = "ebe";
    public static final Logger LOG = LogManager.getLogger("Enhanced Block Entities");
    public static final EBEConfig CONFIG = new EBEConfig();

    public static final TemplateLoader TEMPLATE_LOADER = new TemplateLoader();

    public static final String API_V1 = "ebe_v1";

    @Override
    public void onInitializeClient() {
        initClient();
        EBEEvents.RESOURCE_RELOAD.register(EnhancedBlockEntityRegistry::reloadModels);
        LOG.info("Initializing Enhanced Block Entities");
        EBESetup.applyRenderLayers();
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_LEVEL_TICK.register(WorldUtil.EVENT_LISTENER::onEndTick);
        registerLoaderEvents();
    }

    @SuppressWarnings("unchecked")
    private static void initClient() {
        Platform.forEachApiEntrypoint(API_V1, Consumer.class,
                (modId, init) -> init.accept((Runnable) EnhancedBlockEntities::load));

//? if < 26.4 {
        /*ConditionalItemModelProperties.ID_MAPPER.put(EBEUtil.id("ebe_is_christmas"), EBEIsChristmasProperty.CODEC);
*///?}

        ModelIdentifiers.init();
        EBESetup.setupResourceProviders();

        load();

    }

    private static void registerLoaderEvents() {
//? if < 26.2 {
        /*PictureInPictureRendererRegistry.register(ctx -> new SignGuiElementRenderer(ctx.bufferSource()));
*///?}
//? if >= 26.2 {
        PictureInPictureRendererRegistry.register(ctx -> new SignGuiElementRenderer());
//?}
    }

    public static void reload(ReloadType type) {
        load();
        if (type == ReloadType.WORLD) {
//? if < 26.2 {
            /*Minecraft.getInstance().levelRenderer.allChanged();
*///?}
//? if >= 26.2 {
            Minecraft.getInstance().levelExtractor.allChanged();
//?}
        } else if (type == ReloadType.RESOURCES) {
            Minecraft.getInstance().reloadResourcePacks();
        }
    }

    public static void load() {
        CONFIG.load();

        EnhancedBlockEntityRegistry.clear();
        ResourceUtil.resetBasePack();
        ResourceUtil.resetTopLevelPack();

        if (CONFIG.renderEnhancedChests) {
            EBESetup.setupChests();
            EBESetup.setupRRPChests();
        }

        if (CONFIG.renderEnhancedSigns) {
            EBESetup.setupSigns();
            EBESetup.setupRRPSigns();
        }

        if (CONFIG.renderEnhancedBells) {
            EBESetup.setupBells();
            EBESetup.setupRRPBells();
        }

        //? if < 26.2 {
        /*if (CONFIG.renderEnhancedBeds) {
            EBESetup.setupBeds();
            EBESetup.setupRRPBeds();
        }
        *///?}

        if (CONFIG.renderEnhancedShulkerBoxes) {
            EBESetup.setupShulkerBoxes();
            EBESetup.setupRRPShulkerBoxes();
        }

        if (CONFIG.renderEnhancedDecoratedPots) {
            EBESetup.setupDecoratedPots();
            EBESetup.setupRRPDecoratedPots();
        }
    }
}
