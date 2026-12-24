package com.example.sheepgun;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SheepMinigunItem extends Item {
    public SheepMinigunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide || remaining % 2 != 0) return; // 10 sheep per second

        Sheep sheep = EntityType.SHEEP.create(level);
        if (sheep == null) return;

        Vec3 look = user.getLookAngle();
        Vec3 start = user.getEyePosition().add(look.scale(1.5));
        sheep.moveTo(start.x, start.y - 0.6, start.z, user.getYRot(), user.getXRot());
        sheep.setColor(DyeColor.byId(level.random.nextInt(16)));
        sheep.setDeltaMovement(look.scale(2.0));
        sheep.getPersistentData().putUUID("sheepgun_owner", user.getUUID());
        level.addFreshEntity(sheep);

        level.playSound(null, user.blockPosition(), SoundEvents.SHEEP_AMBIENT,
                SoundSource.PLAYERS, 0.6F, 0.8F + level.random.nextFloat() * 0.6F);
    }
}
