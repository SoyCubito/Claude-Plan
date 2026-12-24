package com.example.sheepgun;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(SheepGun.MODID)
public class SheepGun {
    public static final String MODID = "sheepgun";
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    static final DeferredItem<Item> MINIGUN = ITEMS.register("sheep_minigun",
            () -> new SheepMinigunItem(new Item.Properties().stacksTo(1)));

    public SheepGun(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.COMBAT) e.accept(MINIGUN.get());
        });
        NeoForge.EVENT_BUS.addListener(SheepGun::tickSheep);
    }

    // Flying sheep hurt what they hit and vanish after 5 seconds
    private static void tickSheep(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Sheep sheep) || sheep.level().isClientSide) return;
        var data = sheep.getPersistentData();
        if (!data.contains("sheepgun_owner")) return;

        if (sheep.tickCount > 100) {
            sheep.discard();
            return;
        }
        if (sheep.tickCount > 20) return; // only dangerous while flying

        for (LivingEntity target : sheep.level().getEntitiesOfClass(LivingEntity.class,
                sheep.getBoundingBox().inflate(0.3))) {
            if (target instanceof Sheep || target.getUUID().equals(data.getUUID("sheepgun_owner"))) continue;
            target.hurt(sheep.damageSources().mobAttack(sheep), 4.0F);
            sheep.discard();
            return;
        }
    }
}
