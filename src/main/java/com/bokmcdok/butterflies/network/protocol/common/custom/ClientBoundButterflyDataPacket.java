package com.bokmcdok.butterflies.network.protocol.common.custom;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.butterfly_data.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

/**
 * A network packet used to send butterfly data to the clients.
 * @param data A collection of all the butterfly data the server has.
 */
public record ClientBoundButterflyDataPacket(Collection<ButterflyData> data) implements CustomPacketPayload {

    //  The ID of this packet.
    public static final ResourceLocation ID = new ResourceLocation(ButterfliesMod.MOD_ID, "butterfly_data");

    /**
     * Construct from a byte buffer. Reads the data ready for use.
     * @param buffer The buffer to read the data from.
     */
    public ClientBoundButterflyDataPacket(final FriendlyByteBuf buffer) {
        this((Collection<ButterflyData>) buffer.readCollection(ArrayList::new,
                (entry) -> new ButterflyData.Builder(entry.readInt())
                        .speciesId(entry.readUtf())
                        .size(entry.readEnum(ButterflySize.class))
                        .speed(entry.readEnum(ButterflySpeed.class))
                        .rarity(entry.readEnum(ButterflyRarity.class))
                        .habitats(entry.readEnumSet(ButterflyHabitat.class))
                        .eggLifespan(entry.readInt())
                        .caterpillarLifespan(entry.readInt())
                        .chrysalisLifespan(entry.readInt())
                        .butterflyLifespan(entry.readInt())
                        .foodBlock(entry.readResourceLocation())
                        .foodItem(entry.readResourceLocation())
                        .type(entry.readEnum(ButterflyType.class))
                        .diurnality(entry.readEnum(Diurnality.class))
                        .extraLandingBlocks(entry.readCollection(FriendlyByteBuf.limitValue(HashSet::new, 4), FriendlyByteBuf::readUtf))
                        .plantEffect(entry.readEnum(PlantEffect.class))
                        .eggMultiplier(entry.readEnum(EggMultiplier.class))
                        .modelType(entry.readEnum(ButterflyModelType.class))
                        .caterpillarSounds(entry.readBoolean())
                        .butterflySounds(entry.readBoolean())
                        .traits(entry.readEnumSet(ButterflyTrait.class))
                        .baseVariant(entry.readUtf())
                        .coldVariant(entry.readUtf())
                        .mateVariant(entry.readUtf())
                        .warmVariant(entry.readUtf())
                        .agedVariant(entry.readUtf())
                        .build()));
    }

    /**
     * Write the data to a network buffer.
     * @param buffer The buffer to write to.
     */
    @Override
    public void write(@NotNull FriendlyByteBuf buffer) {
        buffer.writeCollection(data, (collectionBuffer, i) -> {
            collectionBuffer.writeInt(i.butterflyIndex());
            collectionBuffer.writeUtf(i.speciesId().value());
            collectionBuffer.writeEnum(i.size());
            collectionBuffer.writeEnum(i.speed());
            collectionBuffer.writeEnum(i.rarity());
            collectionBuffer.writeEnumSet(i.habitats(), ButterflyHabitat.class);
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
            collectionBuffer.writeEnumSet(i.traits(), ButterflyTrait.class);
            collectionBuffer.writeUtf(i.baseVariant().value());
            collectionBuffer.writeUtf(i.coldVariant().value());
            collectionBuffer.writeUtf(i.mateVariant().value());
            collectionBuffer.writeUtf(i.warmVariant().value());
            collectionBuffer.writeUtf(i.agedVariant().value());
        });
    }

    /**
     * Get the ID of this buffer.
     * @return ResourceLocation containing the buffer ID.
     */
    @Override
    @NotNull
    public ResourceLocation id() {
        return ID;
    }
}
