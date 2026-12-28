package com.flavor_immersed_daily_mari;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Unbreakable;

final class FrozenTilapia extends SwordItem {
    FrozenTilapia() {
        super(Tiers.IRON, new Item.Properties()
                .attributes(SwordItem.createAttributes(Tiers.IRON, 17, -2.4F))
                .component(DataComponents.UNBREAKABLE, new Unbreakable(false)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) {
            BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("primogemcraft:persistent_freeze"))
                    .ifPresent(effect -> target.addEffect(new MobEffectInstance(effect, 40, 0)));
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
