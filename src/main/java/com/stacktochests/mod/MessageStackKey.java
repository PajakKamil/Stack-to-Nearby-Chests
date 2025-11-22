package com.stacktochests.mod;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class MessageStackKey implements IMessage {
    // No payload needed
    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<MessageStackKey, IMessage> {
        @Override
        public IMessage onMessage(MessageStackKey message, MessageContext ctx) {
            EntityPlayerMP serverPlayer = ctx.getServerHandler().player;
            // Ensure we run on the main server thread
            serverPlayer.getServerWorld().addScheduledTask(() -> {
                // Perform stacking on the server side and send positions back to client for highlighting
                StackEventHandler.StackResult result = new StackEventHandler().performStacking(serverPlayer);
                if (result != null && !result.affectedPositions.isEmpty()) {
                    NetworkHandler.INSTANCE.sendTo(new MessageStackResult(result.affectedPositions), serverPlayer);
                }
            });
            return null; // no response packet
        }
    }
}
