package org.mirror.relicgoety;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.utils.SEHelper;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.api.relics.data.RelicData;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

abstract class ResearchRelicItem extends RelicItem {
    private static final String ABILITY = "attunement";
    private static final String USE = "use";
    abstract AbilityStatTemplate createStatTemplate();

    @Override
    public String getURI(LivingEntity entity, ItemStack stack) {
        return "https://neocodder-mine.github.io/jorik-labs/wiki.html?mod=reliquified&article="
                + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }

    @Override
    public RelicData getRelicData(LivingEntity entity, ItemStack stack) {
        var data = super.getRelicData(entity, stack);
        if (this instanceof CompulsionPearlItem || this instanceof GhosteCloackItem) {
            var leveling = data.getLevelingData();
            if (leveling.getRank() > maxRank()) {
                // Older copies can have ranks VI-X; keep their level and XP when reducing the rank cap.
                leveling.setRank(maxRank());
            }
        }
        var abilities = data.getAbilitiesData();
        for (var entry : abilities.getComponent().getAbilities().entrySet()) {
            var component = entry.getValue();
            var mode = component.getMode();
            if (!"enabled".equals(mode) && !"disabled".equals(mode)) {
                continue;
            }
            var ability = abilities.getAbilityData(entry.getKey());
            if (ability != null && ability.getTemplate().getModes().isEmpty()) {
                ability.setComponent(component.toBuilder()
                        .mode("")
                        .enabled(!"disabled".equals(mode))
                        .build());
            }
        }
        return data;
    }

    AbilityData ability(Player player, ItemStack stack) {
        return getRelicData(player, stack).getAbilitiesData().getAbilityData(ABILITY);
    }

    Optional<AbilityData> equippedAbility(Player player, String slot) {
        return equippedAbility(player, slot, ABILITY);
    }

    Optional<AbilityData> equippedAbility(Player player, String slot, String abilityId) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inventory -> inventory.findCurios(stack -> stack.is(this), false, slot).stream()
                        .map(result -> getRelicData(player, result.stack()).getAbilitiesData().getAbilityData(abilityId))
                        .filter(ability -> ability != null && ability.canPlayerUse(player))
                        .findFirst());
    }

    double value(AbilityData ability) {
        var stat = getDefaultAbilityTemplate(ABILITY).getStats().keySet().iterator().next();
        return Math.round(statValue(ability, stat));
    }

    static double statValue(AbilityData ability, String id) {
        var stat = ability.getStatData(id);
        return stat.getStacking().clampedTotal(stat.getValue());
    }

    static boolean hostileTo(Player player, LivingEntity target) {
        if (!(target instanceof Enemy) || !target.isAlive() || target.isSpectator() || player.isAlliedTo(target)
                || target instanceof IOwned servant && player.getUUID().equals(servant.getOwnerId())) {
            return false;
        }
        var souls = SEHelper.getCapability(player);
        return !souls.allyList().contains(target.getUUID()) && !souls.allyTypeList().contains(target.getType());
    }

    static void awardExperience(AbilityData ability, double amount) {
        ability.getAbilitiesData().getRelicData().getLevelingData().addExperience(ABILITY, USE, amount);
    }

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .activeContainers(RelicsRelicContainers.CURIOS.get())
                .leveling(LevelingTemplate.builder().initialCost(100).step(100).maxRank(maxRank()).build())
                .abilities(abilities().build())
                .build();
    }

    int maxRank() {
        return 5;
    }

    AbilitiesTemplate.AbilitiesTemplateBuilder abilities() {
        return AbilitiesTemplate.builder()
                        .ability(primaryAbility().build());
    }

    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return upgradeableAbility(ABILITY)
                .experienceSources(ExperienceSourcesTemplate.builder().source(USE).build())
                .stat(createStatTemplate());
    }

    AbilityTemplate.AbilityTemplateBuilder upgradeableAbility(String id) {
        // Each weighted ability contributes 35 levels at the final rank.
        var builder = switch (maxRank()) {
            case 5 -> AbilityTemplate.builder(id).levelContribution(10).levelContributionRankModifier(0.24);
            case 10 -> AbilityTemplate.builder(id).levelContribution(11).levelContributionRankModifier(0.092);
            default -> throw new IllegalStateException("No 35-step progression for rank " + maxRank());
        };
        return builder.research(ResearchTemplate.builder()
                .star(0, 10, 2).star(1, 10, 28).star(2, 10, 18).star(3, 2, 18).star(4, 19, 18)
                .link(0, 2).link(2, 3).link(2, 4).link(2, 1)
                .build());
    }

    static AbilityStatTemplate stat(String id, int first, int best, int target) {
        return AbilityStatTemplate.builder(id)
                .stacking(StatStackingType.BEST)
                .initialValue(first, best)
                .thresholdValue(Math.min(first, target), Math.max(first, target))
                .targetValue(RelicsScalingModels.ADDITIVE.get(), target)
                .formatValue(Math::round)
                .build();
    }
}
