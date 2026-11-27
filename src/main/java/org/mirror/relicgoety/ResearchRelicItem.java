package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.Optional;
import top.theillusivec4.curios.api.CuriosApi;

abstract class ResearchRelicItem extends RelicItem {
    private static final String ABILITY = "attunement";
    private static final String USE = "use";
    abstract AbilityStatTemplate createStatTemplate();

    AbilityData ability(Player player, ItemStack stack) {
        return getRelicData(player, stack).getAbilitiesData().getAbilityData(ABILITY);
    }

    Optional<AbilityData> equippedAbility(Player player, String slot) {
        return equippedAbility(player, slot, ABILITY);
    }

    Optional<AbilityData> equippedAbility(Player player, String slot, String abilityId) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inventory -> inventory.findFirstCurio(stack -> stack.is(this), false, slot))
                .map(result -> getRelicData(player, result.stack()).getAbilitiesData().getAbilityData(abilityId))
                .filter(ability -> ability.canPlayerUse(player));
    }

    double value(AbilityData ability) {
        var stat = getDefaultAbilityTemplate(ABILITY).getStats().keySet().iterator().next();
        return Math.round(ability.getStatData(stat).getValue());
    }

    static void awardExperience(AbilityData ability, double amount) {
        ability.getAbilitiesData().getRelicData().getLevelingData().addExperience(ABILITY, USE, amount);
    }

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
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
        // Relics adds ceil(current cap * modifier) per rank. Both schedules end at 35.
        var builder = switch (maxRank()) {
            case 5 -> AbilityTemplate.builder(id).initialMaxLevel(10).maxLevelRankModifier(0.24);
            case 10 -> AbilityTemplate.builder(id).initialMaxLevel(11).maxLevelRankModifier(0.092);
            default -> throw new IllegalStateException("No 35-step progression for rank " + maxRank());
        };
        return builder.research(ResearchTemplate.builder()
                .star(0, 10, 2).star(1, 10, 28).star(2, 10, 18).star(3, 2, 18).star(4, 19, 18)
                .link(0, 2).link(2, 3).link(2, 4).link(2, 1)
                .build());
    }

    static AbilityStatTemplate stat(String id, int first, int best, int target) {
        return AbilityStatTemplate.builder(id)
                .initialValue(first, best)
                .thresholdValue(Math.min(first, target), Math.max(first, target))
                .targetValue(RelicsScalingModels.ADDITIVE.get(), target)
                .formatValue(Math::round)
                .build();
    }
}
