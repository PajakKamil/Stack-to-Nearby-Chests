package com.stacktochests.mod;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import org.apache.logging.log4j.Logger;

@Mod(modid = StackToNearbyChests.MODID, name = StackToNearbyChests.NAME, version = StackToNearbyChests.VERSION)
public class StackToNearbyChests {
    public static final String MODID = "stacktochests";
    public static final String NAME = "Stack to Nearby Chests";
    public static final String VERSION = "1.12.2";

    private static Logger logger;
    
    @SideOnly(Side.CLIENT)
    public static KeyBinding stackKey;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        logger.info("Initializing Stack to Nearby Chests mod");

        // Initialize networking (both sides)
        NetworkHandler.init();
        
        // Register keybinding on client side only
        if (event.getSide() == Side.CLIENT) {
            stackKey = new KeyBinding("key.stacktochests.stack", Keyboard.KEY_SEMICOLON, "key.categories.inventory");
            ClientRegistry.registerKeyBinding(stackKey);
        }
        
        // Register event handler and client highlight renderer
        MinecraftForge.EVENT_BUS.register(new StackEventHandler());
        if (event.getSide() == Side.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new HighlightRenderer());
        }
    }
    
    public static Logger getLogger() {
        return logger;
    }
}
