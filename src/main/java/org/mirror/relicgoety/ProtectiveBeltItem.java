package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;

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
                .rankModifier(5, LAST_STAND);
    }
}
