package org.mirror.relicgoety;

import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

public final class SoulMending {
    private SoulMending() {}

    public static boolean repair(ServerPlayer player, ItemStack stack) {
        var item = stack.getItem();
        if (stack.getCount() != 1 || !(item instanceof DiggerItem || item instanceof SwordItem
                || item instanceof ProjectileWeaponItem || item instanceof TridentItem || item instanceof MaceItem
                || item instanceof ShearsItem || item instanceof FishingRodItem || item instanceof ArmorItem)) {
            return false;
        }
        long now = player.serverLevel().getServer().overworld().getGameTime();
        if (now < player.getData(ReliquifiedGoety.SOUL_MENDING_READY_AT)) {
            return false;
        }
        var ability = ReliquifiedGoety.GHOSTE_CLOACK.get()
                .equippedAbility(player, "back", GhosteCloackItem.SOUL_MENDING).orElse(null);
        if (ability == null || (item instanceof ArmorItem
                && !ability.getRankModifierData(GhosteCloackItem.ARMOR_MENDING).isEnabled())) {
            return false;
        }

        int durability = Math.clamp(Math.round(ResearchRelicItem.statValue(ability, "durability")), 1, stack.getMaxDamage());
        long cooldown = Math.max(90, Math.round(ResearchRelicItem.statValue(ability, "cooldown")));
        player.setData(ReliquifiedGoety.SOUL_MENDING_READY_AT, now + cooldown * 20);
        if (SEHelper.getSoulsAmount(player, durability)) {
            SEHelper.decreaseSoulsNoDiscount(player, durability);
        } else {
            durability = 1;
            if (player.getHealth() > 4) {
                player.setHealth(player.getHealth() - 4);
            } else {
                int hunger = (int) Math.max(45, Math.round(ResearchRelicItem.statValue(ability, "hunger")));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, hunger * 20, 0));
            }
        }
        stack.setDamageValue(stack.getMaxDamage() - durability);
        var level = player.serverLevel();
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1, 1);
        level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 0.5, player.getZ(),
                14, 0.3, 0.5, 0.3, 0.025);
        return true;
    }
}
