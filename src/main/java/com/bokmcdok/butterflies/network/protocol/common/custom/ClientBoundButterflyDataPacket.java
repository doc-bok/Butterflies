package com.bokmcdok.butterflies.network.protocol.common.custom;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyHabitat;
import com.bokmcdok.butterflies.butterfly_data.ButterflyTrait;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * A network packet used to send butterfly data to the clients.
 * @param data A collection of all the butterfly data the server has.
 */
public record ClientBoundButterflyDataPacket(Collection<ButterflyData> data) {

    //  The ID of this packet.
    public static final ResourceLocation ID = new ResourceLocation(ButterfliesMod.MOD_ID, "butterfly_data");

    /**
     * Write the data to a network buffer.
     * @param buffer The buffer to write to.
     */
    public void write(@NotNull FriendlyByteBuf buffer) {
        buffer.writeCollection(data, (collectionBuffer, i) -> {
            collectionBuffer.writeInt(i.butterflyIndex());
            collectionBuffer.writeUtf(i.speciesId().value());
            collectionBuffer.writeEnum(i.size());
            collectionBuffer.writeEnum(i.speed());
            collectionBuffer.writeEnum(i.rarity());
            collectionBuffer.writeCollection(i.habitats(), FriendlyByteBuf::writeEnum);;
            collectionBuffer.writeInt(i.eggLifespan());
            collectionBuffer.writeInt(i.caterpillarLifespan());
            collectionBuffer.writeInt(i.chrysalisLifespan());
            collectionBuffer.writeInt(i.butterflyLifespan());
            collectionBuffer.writeResourceLocation(i.foodBlock());
            collectionBuffer.writeResourceLocation(i.foodItem());
            collectionBuffer.writeEnum(i.type());
            collectionBuffer.writeEnum(i.diurnality());
            collectionBuffer.writeCollection(i.extraLandingBlocks(), FriendlyByteBuf::writeUtf);
            collectionBuffer.writeEnum(i.plantEffect());
            collectionBuffer.writeEnum(i.eggMultiplier());
            collectionBuffer.writeEnum(i.modelType());
            collectionBuffer.writeBoolean(i.caterpillarSounds());
            collectionBuffer.writeBoolean(i.butterflySounds());
            collectionBuffer.writeCollection(i.traits(), FriendlyByteBuf::writeEnum);;
            collectionBuffer.writeUtf(i.baseVariant().value());
            collectionBuffer.writeUtf(i.coldVariant().value());
            collectionBuffer.writeUtf(i.mateVariant().value());
            collectionBuffer.writeUtf(i.warmVariant().value());
            collectionBuffer.writeUtf(i.agedVariant().value());
        });
    }

    /**
     * Get the buffer to send to a client.
     * @return The buffer to send.
     */
    public FriendlyByteBuf getBuffer() {
        FriendlyByteBuf result = new FriendlyByteBuf(Unpooled.buffer());
        write(result);
        return result;
    }
}
