package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;

final class FlamingQuiverItem extends ResearchRelicItem {
    static final String COOLDOWN = "cooldown";
    static final String SHOTS = "shots";
    static final String CROSSBOW = "crossbow";
    static final String DOUBLE_SHOT = "double_shot";

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(SHOTS, 7, 8, 14))
                .rankModifier(1, CROSSBOW)
                .rankModifier(5, DOUBLE_SHOT);
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(COOLDOWN, 17, 13, 10);
    }
}
