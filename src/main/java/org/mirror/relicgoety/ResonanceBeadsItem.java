package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootData;

import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import org.mirror.relicgoety.ResearchRelicItem.Ability;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public final class ResonanceBeadsItem extends ResearchRelicItem {
    private static final String WINDOW = "window";
    private static final String GUARD = "guard";
    private static final String QUICKEN = "quicken";
    private static final int COOLDOWN = 12 * 20;
    private static final int GUARD_DURATION = 6 * 20;
    private static final int CAST_LIFETIME = 30 * 20;
    private static final ThreadLocal<Cast> CURRENT_CAST = new ThreadLocal<>();

    @Override
    LootData loot() {
        return LootData.builder().entry("goety:chests/.*", 0.15F).build();
    }

    @Override
    StatData createStatTemplate() {
        return stat(WINDOW, 6, 7, 10);
    }

    @Override
    AbilityData.AbilityDataBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(GUARD, 2, 3, 6));
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown() || !ability(player, stack).hasPoints(35)) {
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            var tag = stack.getOrCreateTag();
            boolean quicken = !tag.getBoolean(QUICKEN);
            tag.putBoolean(QUICKEN, quicken);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "relics.description.resonance_beads.ability.attunement.mode." + (quicken ? QUICKEN : GUARD)), true);
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static Ability heldAbility(ServerPlayer player) {
        ItemStack stack = player.getOffhandItem();
        if (stack.getItem() instanceof ResonanceBeadsItem beads) {
            var ability = beads.ability(player, stack);
            if (ability.available()) {
                return ability;
            }
        }
        return null;
    }

    public static void cast(LivingEntity caster, ItemStack wand, ISpell spell, Runnable action, boolean ongoing) {
        if (!(caster instanceof ServerPlayer player) || wand != player.getMainHandItem()
                || spell.getSpellType() == SpellType.NONE || heldAbility(player) == null) {
            action.run();
            return;
        }

        var state = ReliquifiedGoety.RESONANCE.get(player);
        Cast cast = state.channel;
        var school = spell.getSpellType();
        var beads = player.getOffhandItem();
        if (cast == null || cast.school != school || cast.wand != wand || cast.beads != beads) {
            cast = new Cast(player, wand, beads, school);
        }
        state.channel = ongoing ? cast : null;
        cast.expires = player.serverLevel().getGameTime() + CAST_LIFETIME;

        var previous = CURRENT_CAST.get();
        CURRENT_CAST.set(cast);
        try {
            action.run();
        } finally {
            if (previous == null) {
                CURRENT_CAST.remove();
            } else {
                CURRENT_CAST.set(previous);
            }
        }
    }

    static void onEntityJoin(EntityJoinLevelEvent event) {
        var cast = CURRENT_CAST.get();
        if (cast != null && !event.loadedFromDisk() && event.getLevel() == cast.player.level()
                && !(event.getEntity() instanceof LivingEntity)) {
            ReliquifiedGoety.RESONANCE_CAST.set(event.getEntity(), cast);
        }
    }

    static void onSpellDamage(LivingDamageEvent event) {
        if (event.getAmount() <= 0 || !(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Entity direct = event.getSource().getDirectEntity();
        var cast = direct == null || direct == player ? CURRENT_CAST.get()
                : ReliquifiedGoety.RESONANCE_CAST.peek(direct);
        var target = event.getEntity();
        long now = player.serverLevel().getGameTime();
        if (cast == null || cast.player != player || cast.beads != player.getOffhandItem()
                || target == player || target.level() != player.level() || now >= cast.expires
                || !cast.hits.add(target.getUUID())) {
            return;
        }

        var state = ReliquifiedGoety.RESONANCE.get(player);
        var ability = heldAbility(player);
        if (ability == null || player.getCooldowns().isOnCooldown(ReliquifiedGoety.RESONANCE_BEADS.get())) {
            return;
        }

        var id = target.getUUID();
        var mark = state.marks.get(id);
        if (mark == null || mark.expires <= now || mark.beads != cast.beads) {
            if (target.isAlive()) {
                long window = net.minecraft.util.Mth.clamp((int) Math.round(ResearchRelicItem.statValue(ability, WINDOW)), 6, 10);
                state.marks.put(id, new Mark(cast.school, cast.beads, now + window * 20));
                showMark(player, target);
            }
            return;
        }
        if (mark.school == cast.school) {
            return;
        }

        state.marks.clear();
        player.getCooldowns().addCooldown(ReliquifiedGoety.RESONANCE_BEADS.get(), COOLDOWN);
        boolean quicken = ability.stack().getOrCreateTag().getBoolean(QUICKEN)
                && ability.hasPoints(35);
        float guard = net.minecraft.util.Mth.clamp((int) Math.round(ResearchRelicItem.statValue(ability, GUARD)), 2, 6);
        state.reward = new Reward(cast.beads, quicken, guard, now + (quicken ? COOLDOWN : GUARD_DURATION));
        awardExperience(ability, 12);
        player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.75F, 1.3F);
        showReward(player, quicken);
    }

    static void onIncomingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0
                || event.getSource().getEntity() == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        var state = ReliquifiedGoety.RESONANCE.peek(player);
        var reward = state == null ? null : state.reward;
        if (reward != null && !reward.quicken && reward.beads == player.getOffhandItem()
                && reward.expires > player.serverLevel().getGameTime() && heldAbility(player) != null) {
            event.setAmount(event.getAmount() - Math.min(event.getAmount() * 0.5F, reward.guard));
            state.reward = null;
        }
    }

    static void onUseStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getItem() != player.getMainHandItem()
                || !(event.getItem().getItem() instanceof DarkWand wand)) {
            return;
        }
        var state = ReliquifiedGoety.RESONANCE.peek(player);
        if (state == null) {
            return;
        }
        state.channel = null;
        state.acceleratedWand = ItemStack.EMPTY;
        var reward = state.reward;
        var spell = wand.getSpell(event.getItem());
        if (reward != null && reward.quicken && reward.beads == player.getOffhandItem()
                && reward.expires > player.serverLevel().getGameTime() && heldAbility(player) != null
                && event.getDuration() > 1 && spell != null && !(spell instanceof IChargingSpell)) {
            state.reward = null;
            state.acceleratedWand = event.getItem();
            state.acceleratedDuration = Math.max(1, event.getDuration() * 3 / 4);
            event.setDuration(state.acceleratedDuration);
        }
    }

    public static int useDuration(LivingEntity caster, ItemStack wand, int duration) {
        if (caster instanceof ServerPlayer player) {
            var state = ReliquifiedGoety.RESONANCE.peek(player);
            if (state != null && state.acceleratedWand == wand) {
                return state.acceleratedDuration;
            }
        }
        return duration;
    }

    static void onTick(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }
        var state = ReliquifiedGoety.RESONANCE.peek(player);
        if (state == null) {
            return;
        }
        if (!player.isUsingItem()) {
            state.acceleratedWand = ItemStack.EMPTY;
            state.channel = null;
        }
        if (player.tickCount % 5 != 0) {
            return;
        }

        var level = player.serverLevel();
        long now = level.getGameTime();
        state.marks.entrySet().removeIf(entry -> {
            var mark = entry.getValue();
            if (mark.expires <= now || mark.beads != player.getOffhandItem()
                    || !(level.getEntity(entry.getKey()) instanceof LivingEntity target) || !target.isAlive()) {
                return true;
            }
            showMark(player, target);
            return false;
        });
        if (state.reward != null) {
            if (state.reward.expires <= now || state.reward.beads != player.getOffhandItem()) {
                state.reward = null;
            } else if (!state.reward.quicken) {
                showReward(player, false);
            }
        }
    }

    private static void showMark(ServerPlayer player, LivingEntity target) {
        player.serverLevel().sendParticles(player, new ResonanceMarkOptions(target.getId()), true,
                target.getX(), target.getY() + target.getBbHeight() + 0.5, target.getZ(), 1, 0, 0, 0, 0);
    }

    private static void showReward(ServerPlayer player, boolean quicken) {
        var particle = quicken ? ParticleTypes.ENCHANT : ParticleTypes.SOUL_FIRE_FLAME;
        for (int point = 0; point < 6; point++) {
            double angle = point * (Math.PI * 2) / 6 + player.tickCount * 0.12;
            player.serverLevel().sendParticles(player, particle, false, player.getX() + Math.cos(angle) * 0.65,
                    player.getY() + 0.8, player.getZ() + Math.sin(angle) * 0.65, 1, 0, 0, 0, 0);
        }
    }

    static final class State {
        final Map<UUID, Mark> marks = new HashMap<>();
        Reward reward;
        Cast channel;
        ItemStack acceleratedWand = ItemStack.EMPTY;
        int acceleratedDuration;
    }

    private record Mark(SpellType school, ItemStack beads, long expires) {}

    private record Reward(ItemStack beads, boolean quicken, float guard, long expires) {}

    static final class Cast {
        final ServerPlayer player;
        final ItemStack wand;
        final ItemStack beads;
        final SpellType school;
        final Set<UUID> hits = new HashSet<>();
        long expires;

        Cast(ServerPlayer player, ItemStack wand, ItemStack beads, SpellType school) {
            this.player = player;
            this.wand = wand;
            this.beads = beads;
            this.school = school;
        }
    }
}
