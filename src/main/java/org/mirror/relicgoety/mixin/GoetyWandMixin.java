package org.mirror.relicgoety.mixin;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.SEHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.mirror.relicgoety.ResonanceBeadsItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = DarkWand.class, remap = false)
abstract class GoetyWandMixin {
    private static final String MAGIC_RESULTS = "MagicResults(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)V";

    // Goety applies discounts and event adjustments inside decreaseSouls, before the spell runs.
    @WrapOperation(method = MAGIC_RESULTS, at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/utils/SEHelper;decreaseSouls(Lnet/minecraft/world/entity/player/Player;I)V"))
    private void relicgoety$trackPayment(Player player, int cost, Operation<Void> original,
                                         @Share("paid") LocalIntRef paid) {
        if (!(player.getOffhandItem().getItem() instanceof ResonanceBeadsItem)) {
            original.call(player, cost);
            return;
        }
        int before = SEHelper.getSoulAmountInt(player);
        original.call(player, cost);
        paid.set(Math.max(0, before - SEHelper.getSoulAmountInt(player)));
    }

    @WrapOperation(method = MAGIC_RESULTS,
            at = @At(value = "INVOKE", target = "Lcom/Vivideru/Goety/common/magic/SpellTypeDamage;cast(Lcom/Polarice3/Goety/api/magic/ISpell;Ljava/lang/Runnable;)V"))
    private void relicgoety$recordSpell(ISpell spell, Runnable cast, Operation<Void> original,
                                        ItemStack wand, Level level, LivingEntity caster, ISpell requested,
                                        @Share("paid") LocalIntRef paid) {
        ResonanceBeadsItem.cast(caster, wand, spell, () -> original.call(spell, cast), false, paid.get());
    }

    @WrapOperation(method = "onUseTick", at = @At(value = "INVOKE",
            target = "Lcom/Vivideru/Goety/common/magic/SpellTypeDamage;cast(Lcom/Polarice3/Goety/api/magic/ISpell;Ljava/lang/Runnable;)V"))
    private void relicgoety$recordOngoingSpell(ISpell spell, Runnable cast, Operation<Void> original,
                                               Level level, LivingEntity caster, ItemStack wand, int remaining) {
        ResonanceBeadsItem.cast(caster, wand, spell, () -> original.call(spell, cast), true, 0);
    }

    @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/api/magic/ISpell;stopSpell(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;ILcom/Polarice3/Goety/common/magic/SpellStat;)V"))
    private void relicgoety$recordReleasedSpell(ISpell spell, ServerLevel level, LivingEntity caster,
                                                ItemStack wand, ItemStack focus, int elapsed, SpellStat stats,
                                                Operation<Void> original) {
        ResonanceBeadsItem.cast(caster, wand, spell, () -> original.call(spell, level, caster, wand, focus, elapsed, stats), false, 0);
    }

    @WrapOperation(method = {"onUseTick", "releaseUsing"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getUseDuration(Lnet/minecraft/world/entity/LivingEntity;)I"))
    private int relicgoety$useDuration(ItemStack wand, LivingEntity caster, Operation<Integer> original) {
        return ResonanceBeadsItem.useDuration(caster, wand, original.call(wand, caster));
    }
}
