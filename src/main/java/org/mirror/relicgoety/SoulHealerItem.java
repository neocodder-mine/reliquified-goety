package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;

final class SoulHealerItem extends ResearchRelicItem {
    static final String CLEANSE = "cleanse";
    static final String OVERFLOW = "overflow";
    static final String LAST_HOPE = "last_hope";

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .rankModifier(1, CLEANSE)
                .rankModifier(3, OVERFLOW)
                .rankModifier(5, LAST_HOPE)
                .research(ResearchTemplate.builder()
                        .star(0, 7, 9).star(1, 14, 9).star(2, 11, 18).star(3, 5, 13)
                        .star(4, 16, 13).star(5, 10, 11)
                        .link(0, 3).link(1, 4).link(0, 5).link(5, 1).link(3, 2).link(2, 4)
                        .build());
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat("healing", 7, 9, 16);
    }
}
