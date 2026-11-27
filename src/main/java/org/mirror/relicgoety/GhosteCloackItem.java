package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;

final class GhosteCloackItem extends ResearchRelicItem {
    static final String REDUCTION = "reduction";
    static final String HIT_INTERVAL = "hit_interval";
    static final String BREATH = "ghost_breath";
    static final String SOUL_MENDING = "soul_mending";
    static final String ARMOR_MENDING = "armor_mending";

    @Override
    int maxRank() {
        return 10;
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(REDUCTION, 10, 15, 50);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility().stat(stat(HIT_INTERVAL, 15, 12, 5));
    }

    @Override
    AbilitiesTemplate.AbilitiesTemplateBuilder abilities() {
        return super.abilities().ability(upgradeableAbility(BREATH)
                .requiredLevel(5)
                .stat(stat("duration", 3, 4, 20))
                .modes("enabled", "disabled")
                .build())
                .ability(upgradeableAbility(SOUL_MENDING)
                        .rankModifier(10, ARMOR_MENDING)
                        .requiredLevel(5)
                        .stat(stat("durability", 15, 20, 50))
                        .stat(stat("cooldown", 120, 110, 90))
                        .stat(stat("hunger", 90, 80, 45))
                        .build());
    }
}
