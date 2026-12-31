package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;

final class BootsOfSwiftnessItem extends ResearchRelicItem {
    static final String LIGHT_STEP = "light_step";
    static final String SKY_STEP = "sky_step";
    static final String EVASION = "evasion";
    static final String SKY_WALK = "slow_falling"; // Preserve the existing research key.
    static final String DURATION = "duration";
    static final String SPEED = "speed";

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(SPEED, 16, 24, 50);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .research(ResearchTemplate.builder()
                        .star(0, 3, 21).star(1, 8, 18).star(2, 10, 10).star(3, 16, 11)
                        .star(4, 14, 17).star(5, 12, 21).star(6, 5, 23).star(7, 16, 23)
                        .star(8, 20, 19)
                        .link(0, 1).link(1, 2).link(2, 3).link(3, 4).link(4, 5).link(5, 6)
                        .link(6, 0).link(5, 7).link(7, 8)
                        .build())
                .rankModifier(1, LIGHT_STEP)
                .rankModifier(3, EVASION);
    }

    @Override
    AbilitiesTemplate.AbilitiesTemplateBuilder abilities() {
        return super.abilities().ability(upgradeableAbility(SKY_WALK)
                .research(ResearchTemplate.builder()
                        .star(0, 5, 26).star(1, 8, 20).star(2, 13, 19).star(3, 11, 22)
                        .star(4, 6, 14).star(5, 10, 9).star(6, 14, 10).star(7, 17, 5)
                        .link(0, 1).link(1, 2).link(2, 3).link(3, 0).link(4, 5).link(5, 6)
                        .link(6, 4).link(6, 7)
                        .build())
                .rankModifier(5, SKY_STEP)
                .levelWeight(0)
                .requiredLevel(5)
                .stat(stat(DURATION, 6, 10, 30))
                .build());
    }
}
