package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;

final class FlamingQuiverItem extends ResearchRelicItem {
    static final String SOUL_FLAME = "soul_flame";
    static final String COOLDOWN = "cooldown";
    static final String SHOTS = "shots";
    static final String CROSSBOW = "crossbow";
    static final String DOUBLE_SHOT = "double_shot";

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(SHOTS, 7, 8, 14))
                .rankModifier(1, CROSSBOW)
                .rankModifier(3, SOUL_FLAME)
                .rankModifier(5, DOUBLE_SHOT)
                .research(ResearchTemplate.builder()
                        .star(0, 0, 1).star(1, 3, 6).star(2, 5, 4).star(3, 20, 21)
                        .star(4, 13, 2).star(5, 19, 8).star(6, 2, 18).star(7, 8, 24)
                        .link(0, 1).link(0, 2).link(2, 3).link(1, 3).link(6, 7).link(4, 5)
                        .build());
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(COOLDOWN, 17, 13, 10);
    }
}
