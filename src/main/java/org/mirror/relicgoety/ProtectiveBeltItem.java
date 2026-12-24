package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;

final class ProtectiveBeltItem extends ResearchRelicItem {
    static final String SHIELDS = "shields";
    static final String COOLDOWN = "cooldown";
    static final String SOUL_FRAGMENTS = "soul_fragments";
    static final String REINFORCED = "reinforced";
    static final String LAST_STAND = "last_stand";

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(SHIELDS, 3, 3, 8);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility().stat(stat(COOLDOWN, 120, 120, 90))
                .rankModifier(1, SOUL_FRAGMENTS)
                .rankModifier(3, REINFORCED)
                .rankModifier(5, LAST_STAND)
                .research(ResearchTemplate.builder()
                        .star(0, 7, 11).star(1, 15, 11).star(2, 15, 18).star(3, 7, 18)
                        .star(4, 11, 22).star(5, 11, 27).star(6, 0, 8).star(7, 5, 3)
                        .star(8, 17, 3).star(9, 21, 8).star(10, 21, 18).star(11, 0, 18)
                        .link(5, 11).link(11, 6).link(6, 7).link(7, 8).link(8, 9).link(9, 10)
                        .link(10, 5).link(0, 1).link(1, 2).link(0, 3).link(3, 4).link(4, 2)
                        .build());
    }
}
