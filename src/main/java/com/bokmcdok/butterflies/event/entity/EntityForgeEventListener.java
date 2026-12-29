package com.bokmcdok.butterflies.event.entity;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyTrait;
import com.bokmcdok.butterflies.world.entity.animal.*;
import com.bokmcdok.butterflies.world.entity.monster.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Holds event listeners for entities. */
@Mod.EventBusSubscriber(modid = ButterfliesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EntityForgeEventListener {

    /**
     * On joining the world modify entities' goals so butterflies have predators.
     *
     * @param event Information for the event.
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {

        //  Cat
        if (event.getEntity() instanceof Cat cat) {
            cat.targetSelector.addGoal(
                    1,
                    new NonTameRandomTargetGoal<>(
                            cat,
                            Butterfly.class,
                            false,
                            EntityForgeEventListener::isButterflyAttackableByCat));
        }

        //  Foxes
        if (event.getEntity() instanceof Fox fox) {
            fox.targetSelector.addGoal(
                    5,
                    new NearestAttackableTargetGoal<>(
                            fox,
                            Butterfly.class,
                            false,
                            EntityForgeEventListener::isButterflyEdible));
        }

        //  Ocelots and Parrots
        if (event.getEntity() instanceof Ocelot || event.getEntity() instanceof Parrot) {

            Mob mob = (Mob) event.getEntity();
            mob.targetSelector.addGoal(
                    1,
                    new NearestAttackableTargetGoal<>(
                            mob,
                            Butterfly.class,
                            false,
                            EntityForgeEventListener::isButterflyEdible));
        }

        //  Spiders, Cave Spiders, Witches, and Zombies of all kinds
        if (event.getEntity() instanceof Spider
                || event.getEntity() instanceof Witch
                || event.getEntity() instanceof Zombie) {

            Mob mob = (Mob) event.getEntity();
            mob.targetSelector.addGoal(
                    4,
                    new NearestAttackableTargetGoal<>(
                            mob,
                            Butterfly.class,
                            false,
                            EntityForgeEventListener::isButterflyEdible));
        }

        //  Wolf
        if (event.getEntity() instanceof Wolf wolf) {
            wolf.targetSelector.addGoal(
                    5,
                    new NonTameRandomTargetGoal<>(
                            wolf,
                            Butterfly.class,
                            false,
                            EntityForgeEventListener::isButterflyEdible));
        }
    }

    /**
     * Used to stop entities from attacking inedible butterflies.
     *
     * @param entity The entity the cat wants to target.
     * @return TRUE if the entity is any butterfly except for a Forester.
     */
    private static boolean isButterflyEdible(LivingEntity entity) {
        if (entity instanceof Butterfly butterfly) {
            ButterflyData data = butterfly.getData();
            if (data != null) {
                return !data.hasTrait(ButterflyTrait.INEDIBLE);
            }
        }

        return false;
    }

    /**
     * Used to stop cats from attacking forester butterflies.
     *
     * @param entity The entity the cat wants to target.
     * @return TRUE if the entity is any butterfly except for a Forester.
     */
    private static boolean isButterflyAttackableByCat(LivingEntity entity) {
        if (entity instanceof Butterfly butterfly) {
            ButterflyData data = butterfly.getData();
            if (data != null) {
                return !data.hasTrait(ButterflyTrait.CATFRIEND)
                        && isButterflyEdible(entity);
            }
        }

        return false;
    }
}
