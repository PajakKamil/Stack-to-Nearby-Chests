package com.stacktochests.mod;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.List;

public class MessageStackResult implements IMessage {
    public List<BlockPos> positions = new ArrayList<>();

    public MessageStackResult() {}

    public MessageStackResult(List<BlockPos> positions) {
        this.positions = positions;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int size = buf.readInt();
        positions = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            int x = buf.readInt();
            int y = buf.readInt();
            int z = buf.readInt();
            positions.add(new BlockPos(x, y, z));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(positions.size());
        for (BlockPos pos : positions) {
            buf.writeInt(pos.getX());
            buf.writeInt(pos.getY());
            buf.writeInt(pos.getZ());
        }
    }

    public static class ServerNoopHandler implements IMessageHandler<MessageStackResult, IMessage> {
        @Override
        public IMessage onMessage(MessageStackResult message, MessageContext ctx) {
            // Dedicated server: do nothing. This handler exists only to register the discriminator.
            return null;
        }
    }

    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public static class Handler implements IMessageHandler<MessageStackResult, IMessage> {
        @Override
        public IMessage onMessage(MessageStackResult message, MessageContext ctx) {
            net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() -> {
                HighlightRenderer.addHighlights(message.positions);
            });
            return null;
        }
    }
}
