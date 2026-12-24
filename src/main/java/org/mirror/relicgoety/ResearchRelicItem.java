package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilitiesData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.misc.UpgradeOperation;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Optional;

abstract class ResearchRelicItem extends RelicItem {
    static final String PRIMARY = "attunement";

    record Ability(ResearchRelicItem item, Player player, ItemStack stack, String id) {
        boolean available() {
            return item.canUseAbility(stack, id) && !disabled(stack, id);
        }

        boolean hasPoints(int points) {
            return item.getAbilityPoints(stack, id) >= points;
        }

        Ability other(String id) {
            return new Ability(item, player, stack, id);
        }
    }

    boolean isFlawless(ItemStack stack) {
        if (!isMaxLevel(stack)) return false;
        for (String id : getAbilitiesData().getAbilities().keySet()) {
            if (!isAbilityMaxLevel(stack, id)) return false;
        }
        return getRelicQuality(stack) == getMaxQuality();
    }

    private static boolean disabled(ItemStack stack, String id) {
        var tag = stack.getTagElement(ReliquifiedGoety.MOD_ID);
        return tag != null && tag.getBoolean(id + "_disabled");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        String id = this instanceof GhosteCloackItem ? GhosteCloackItem.BREATH
                : this instanceof AbsorptionRingItem ? AbsorptionRingItem.TORMENT : null;
        if (id == null || !player.isShiftKeyDown()) return super.use(level, player, hand);
        if (!level.isClientSide) {
            boolean enable = disabled(stack, id);
            stack.getOrCreateTagElement(ReliquifiedGoety.MOD_ID).putBoolean(id + "_disabled", !enable);
            var name = Component.translatable("tooltip.relics." + net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(this).getPath() + ".ability." + id);
            player.displayClientMessage(Component.translatable(enable ? "relicgoety.enabled" : "relicgoety.disabled", name), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    Ability ability(Player player, ItemStack stack) {
        return new Ability(this, player, stack, PRIMARY);
    }

    Optional<Ability> equippedAbility(Player player, String slot) {
        return equippedAbility(player, slot, PRIMARY);
    }

    Optional<Ability> equippedAbility(Player player, String slot, String abilityId) {
        return CuriosApi.getCuriosInventory(player).resolve()
                .flatMap(inventory -> inventory.findCurios(stack -> stack.is(this)).stream()
                        .filter(result -> slot.equals(result.slotContext().identifier()))
                        .map(result -> new Ability(this, player, result.stack(), abilityId))
                        .filter(Ability::available)
                        .findFirst());
    }

    double value(Ability ability) {
        String stat = getAbilityData(PRIMARY).getStats().keySet().iterator().next();
        return Math.round(statValue(ability, stat));
    }

    static double statValue(Ability ability, String stat) {
        return ability.item().getAbilityValue(ability.stack(), ability.id(), stat);
    }

    static void awardExperience(Ability ability, int amount) {
        ability.item().spreadExperience(ability.player(), ability.stack(), amount);
    }

    @Override
    public RelicData constructDefaultRelicData() {
        var abilities = abilities().build();
        int maxLevel = abilities.getAbilities().values().stream().mapToInt(AbilityData::getMaxLevel).sum();
        return RelicData.builder()
                .leveling(LevelingData.builder().initialCost(100).step(100).maxLevel(maxLevel).build())
                .abilities(abilities)
                .loot(loot())
                .build();
    }

    LootData loot() {
        return LootData.builder().build();
    }

    AbilitiesData.AbilitiesDataBuilder abilities() {
        return AbilitiesData.builder().ability(primaryAbility().build());
    }

    abstract StatData createStatTemplate();

    AbilityData.AbilityDataBuilder primaryAbility() {
        return upgradeableAbility(PRIMARY, primaryLimit()).stat(createStatTemplate());
    }

    int primaryLimit() {
        return 35;
    }

    static AbilityData.AbilityDataBuilder upgradeableAbility(String id, int limit) {
        return AbilityData.builder(id).maxLevel(limit).requiredPoints(1);
    }

    StatData stat(String id, int first, int best, int target) {
        return stat(id, first, best, target, primaryLimit());
    }

    static StatData stat(String id, int first, int best, int target, int limit) {
        return statBuilder(id, first, best, target, limit).formatValue(Math::round).build();
    }

    static StatData.StatDataBuilder statBuilder(String id, int first, int best, int target, int limit) {
        return StatData.builder(id)
                .initialValue(first, best)
                .thresholdValue(Math.min(first, target), Math.max(first, target))
                .upgradeModifier(UpgradeOperation.ADD, (target - best) / (double) limit);
    }
}
