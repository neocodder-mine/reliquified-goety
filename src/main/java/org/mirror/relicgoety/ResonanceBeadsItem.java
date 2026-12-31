package org.mirror.relicgoety;

import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.utils.SEHelper;
import it.hurts.sskirillss.relics.api.events.relic.abilities.ability.AbilityModeSwitchEvent;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootEntry;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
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
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ResonanceBeadsItem extends ResearchRelicItem {
    private static final String STEADY_RESONANCE = "steady_resonance";
    private static final String SOUL_RESONANCE = "soul_resonance";
    private static final String WINDOW = "window";
    private static final String GUARD = "guard";
    private static final String QUICKEN = "quicken";
    private static final int COOLDOWN = 12 * 20;
    private static final int GUARD_DURATION = 6 * 20;
    private static final int CAST_LIFETIME = 30 * 20;
    private static final ThreadLocal<Cast> CURRENT_CAST = new ThreadLocal<>();

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return super.constructDefaultRelicTemplate().toBuilder()
                .loot(LootTemplate.builder()
                        .entry(LootEntry.builder()
                                .dimension(".*")
                                .biome(".*")
                                .table("goety:chests/.*")
                                .weight(250)
                                .build())
                        .build())
                .build();
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(WINDOW, 6, 7, 10);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .research(ResearchTemplate.builder()
                        .star(0, 3, 12).star(1, 6, 6).star(2, 14, 4).star(3, 18, 7)
                        .star(4, 14, 10).star(5, 19, 19).star(6, 16, 25).star(7, 8, 27)
                        .star(8, 4, 24).star(9, 8, 21).star(10, 11, 16)
                        .link(0, 1).link(1, 2).link(2, 3).link(3, 4).link(4, 10).link(10, 9)
                        .link(9, 8).link(8, 7).link(7, 6).link(6, 5)
                        .build())
                .activeContainers(RelicsRelicContainers.HANDS.get())
                .stat(stat(GUARD, 2, 3, 6))
                .modes(GUARD, QUICKEN)
                .rankModifier(1, STEADY_RESONANCE)
                .rankModifier(3, SOUL_RESONANCE)
                .rankModifier(5, QUICKEN);
    }

    static void onModeSwitch(AbilityModeSwitchEvent event) {
        if (QUICKEN.equals(event.getToMode()) && event.getBearer() instanceof Player player
                && event.getStack().getItem() instanceof ResonanceBeadsItem beads
                && !beads.ability(player, event.getStack()).getRankModifierData(QUICKEN).isUnlocked()) {
            event.setCanceled(true);
        }
    }

    private static AbilityData heldAbility(ServerPlayer player) {
        ItemStack stack = player.getOffhandItem();
        if (stack.getItem() instanceof ResonanceBeadsItem beads) {
            var ability = beads.ability(player, stack);
            if (ability.canPlayerUse(player)) {
                return ability;
            }
        }
        return null;
    }

    public static void cast(LivingEntity caster, ItemStack wand, ISpell spell, Runnable action, boolean ongoing, int paid) {
        if (!(caster instanceof ServerPlayer player) || wand != player.getMainHandItem()
                || spell.getSpellType() == SpellType.NONE || heldAbility(player) == null) {
            action.run();
            return;
        }

        var state = player.getData(ReliquifiedGoety.RESONANCE);
        Cast cast = state.channel;
        var school = spell.getSpellType();
        var beads = player.getOffhandItem();
        if (cast == null || cast.school != school || cast.wand != wand || cast.beads != beads) {
            cast = new Cast(player, wand, beads, school);
        }
        cast.paid = paid;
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
            event.getEntity().setData(ReliquifiedGoety.RESONANCE_CAST, cast);
        }
    }

    static void onSpellDamage(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0 || !(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Entity direct = event.getSource().getDirectEntity();
        var cast = direct == null || direct == player ? CURRENT_CAST.get()
                : direct.getExistingDataOrNull(ReliquifiedGoety.RESONANCE_CAST);
        var target = event.getEntity();
        long now = player.serverLevel().getGameTime();
        if (cast == null || cast.player != player || cast.beads != player.getOffhandItem()
                || target == player || target.level() != player.level() || now >= cast.expires
                || !cast.hits.add(target.getUUID())) {
            return;
        }

        var state = player.getData(ReliquifiedGoety.RESONANCE);
        var ability = heldAbility(player);
        if (ability == null || player.getCooldowns().isOnCooldown(ReliquifiedGoety.RESONANCE_BEADS.get())) {
            return;
        }

        var id = target.getUUID();
        var mark = state.marks.get(id);
        boolean marked = mark != null && mark.expires > now && mark.beads == cast.beads;
        if (!marked || mark.school == cast.school) {
            if (target.isAlive() && (!marked || !mark.refreshed && ability.getRankModifierData(STEADY_RESONANCE).isEnabled())) {
                long window = Math.clamp(Math.round(ResearchRelicItem.statValue(ability, WINDOW)), 6, 10);
                state.marks.put(id, new Mark(cast.school, cast.beads, now + window * 20, marked));
                showMark(player, target);
            }
            return;
        }

        state.marks.clear();
        player.getCooldowns().addCooldown(ReliquifiedGoety.RESONANCE_BEADS.get(), COOLDOWN);
        if (cast.paid >= 5 && ability.getRankModifierData(SOUL_RESONANCE).isEnabled()) {
            SEHelper.increaseSouls(player, Math.min(50, cast.paid / 5));
            cast.paid = 0;
        }
        boolean quicken = QUICKEN.equals(ability.getMode())
                && ability.getRankModifierData(QUICKEN).isUnlocked();
        float guard = Math.clamp(Math.round(ResearchRelicItem.statValue(ability, GUARD)), 2, 6);
        state.reward = new Reward(cast.beads, quicken, guard, now + (quicken ? COOLDOWN : GUARD_DURATION));
        awardExperience(ability, 12);
        player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.75F, 1.3F);
        showReward(player, quicken);
    }

    static void onIncomingDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0
                || event.getSource().getEntity() == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        var state = player.getExistingDataOrNull(ReliquifiedGoety.RESONANCE);
        var reward = state == null ? null : state.reward;
        if (reward != null && !reward.quicken && reward.beads == player.getOffhandItem()
                && reward.expires > player.serverLevel().getGameTime() && heldAbility(player) != null) {
            event.setNewDamage(event.getNewDamage() - Math.min(event.getNewDamage() * 0.5F, reward.guard));
            state.reward = null;
        }
    }

    static void onUseStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getItem().getItem() instanceof DarkWand wand)) {
            return;
        }
        var state = player.getExistingDataOrNull(ReliquifiedGoety.RESONANCE);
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
            var state = player.getExistingDataOrNull(ReliquifiedGoety.RESONANCE);
            if (state != null && state.acceleratedWand == wand) {
                return state.acceleratedDuration;
            }
        }
        return duration;
    }

    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var state = player.getExistingDataOrNull(ReliquifiedGoety.RESONANCE);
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
            double angle = point * Math.TAU / 6 + player.tickCount * 0.12;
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

    private record Mark(SpellType school, ItemStack beads, long expires, boolean refreshed) {}

    private record Reward(ItemStack beads, boolean quicken, float guard, long expires) {}

    static final class Cast {
        final ServerPlayer player;
        final ItemStack wand;
        final ItemStack beads;
        final SpellType school;
        final Set<UUID> hits = new HashSet<>();
        int paid;
        long expires;

        Cast(ServerPlayer player, ItemStack wand, ItemStack beads, SpellType school) {
            this.player = player;
            this.wand = wand;
            this.beads = beads;
            this.school = school;
        }
    }
}
