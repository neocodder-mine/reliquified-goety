package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;

final class GhosteCloackItem extends ResearchRelicItem {
    static final String RESIDUAL_ENERGY = "residual_energy";
    static final String GRAVE_CHILL = "grave_chill";
    static final String REDUCTION = "reduction";
    static final String HIT_INTERVAL = "hit_interval";
    static final String BREATH = "ghost_breath";
    static final String SOUL_MENDING = "soul_mending";
    static final String ARMOR_MENDING = "armor_mending";

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(REDUCTION, 10, 15, 50);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .research(ResearchTemplate.builder()
                        .star(0, 11, 4).star(1, 19, 9).star(2, 18, 19).star(3, 11, 28)
                        .star(4, 4, 20).star(5, 3, 9).star(6, 8, 15).star(7, 14, 15)
                        .link(0, 1).link(1, 2).link(2, 3).link(3, 4).link(4, 5).link(5, 0)
                        .link(5, 6).link(6, 7).link(7, 1)
                        .build())
                .stat(stat(HIT_INTERVAL, 15, 12, 5))
                .rankModifier(1, RESIDUAL_ENERGY);
    }

    @Override
    AbilitiesTemplate.AbilitiesTemplateBuilder abilities() {
        return super.abilities().ability(upgradeableAbility(BREATH)
                .research(ResearchTemplate.builder()
                        .star(0, 5, 9).star(1, 10, 9).star(2, 7, 15).star(3, 16, 27)
                        .link(3, 2).link(2, 1).link(2, 0)
                        .build())
                .rankModifier(3, GRAVE_CHILL)
                .requiredLevel(5)
                .stat(stat("duration", 3, 4, 20))
                .build())
                .ability(upgradeableAbility(SOUL_MENDING)
                        .research(ResearchTemplate.builder()
                                .star(0, 2, 19).star(1, 8, 13).star(2, 12, 22).star(3, 19, 14).star(4, 17, 20)
                                .link(2, 4).link(3, 4).link(1, 0).link(1, 4)
                                .build())
                        .levelWeight(0)
                        .rankModifier(5, ARMOR_MENDING)
                        .requiredLevel(5)
                        .stat(stat("durability", 15, 20, 50))
                        .stat(stat("cooldown", 120, 110, 90))
                        .stat(stat("hunger", 90, 80, 45))
                        .build());
    }
}
