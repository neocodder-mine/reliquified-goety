package org.mirror.relicgoety.mixin;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.mirror.relicgoety.ResonanceBeadsItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = DarkWand.class, remap = false)
abstract class GoetyWandMixin {
    @WrapOperation(method = "MagicResults(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)V",
            at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/api/magic/ISpell;SpellResult(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lcom/Polarice3/Goety/common/magic/SpellStat;)V"))
    private void relicgoety$recordSpell(ISpell spell, ServerLevel level, LivingEntity caster, ItemStack wand,
                                        SpellStat stats, Operation<Void> original) {
        ResonanceBeadsItem.cast(caster, wand, spell, () -> original.call(spell, level, caster, wand, stats), false);
    }

    @WrapOperation(method = {"onUseTick", "m_5929_"}, at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/api/magic/ISpell;useSpell(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;ILcom/Polarice3/Goety/common/magic/SpellStat;)V"))
    private void relicgoety$recordOngoingSpell(ISpell spell, ServerLevel level, LivingEntity caster, ItemStack wand,
                                               int elapsed, SpellStat stats, Operation<Void> original) {
        ResonanceBeadsItem.cast(caster, wand, spell, () -> original.call(spell, level, caster, wand, elapsed, stats), true);
    }

    @WrapOperation(method = {"releaseUsing", "m_5551_"}, at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/api/magic/ISpell;stopSpell(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;ILcom/Polarice3/Goety/common/magic/SpellStat;)V"))
    private void relicgoety$recordReleasedSpell(ISpell spell, ServerLevel level, LivingEntity caster,
                                                ItemStack wand, ItemStack focus, int elapsed, SpellStat stats,
                                                Operation<Void> original) {
        ResonanceBeadsItem.cast(caster, wand, spell, () -> original.call(spell, level, caster, wand, focus, elapsed, stats), false);
    }

    @WrapOperation(method = {"onUseTick", "m_5929_", "releaseUsing", "m_5551_"}, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getUseDuration()I"))
    private int relicgoety$useDuration(ItemStack wand, Operation<Integer> original,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) LivingEntity caster) {
        return ResonanceBeadsItem.useDuration(caster, wand, original.call(wand));
    }

    @WrapOperation(method = {"onUseTick", "m_5929_", "releaseUsing", "m_5551_"}, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;m_41779_()I"))
    private int relicgoety$useDurationSrg(ItemStack wand, Operation<Integer> original,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) LivingEntity caster) {
        return ResonanceBeadsItem.useDuration(caster, wand, original.call(wand));
    }
}
