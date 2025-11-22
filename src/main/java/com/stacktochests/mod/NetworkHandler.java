package com.stacktochests.mod;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class NetworkHandler {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(StackToNearbyChests.MODID);

    public static void init() {
        // Register messages
        INSTANCE.registerMessage(MessageStackKey.Handler.class, MessageStackKey.class, 0, Side.SERVER);
        // Register client-bound result packet on both processes so the discriminator exists everywhere
        if (FMLCommonHandler.instance().getSide().isClient()) {
            // On physical client, register the real client handler to render highlights
            INSTANCE.registerMessage(MessageStackResult.Handler.class, MessageStackResult.class, 1, Side.CLIENT);
        } else {
            // On dedicated server, register a no-op handler to establish the discriminator without client classloading
            INSTANCE.registerMessage(MessageStackResult.ServerNoopHandler.class, MessageStackResult.class, 1, Side.CLIENT);
        }
    }
}
