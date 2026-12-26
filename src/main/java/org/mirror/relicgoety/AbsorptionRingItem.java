package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

final class AbsorptionRingItem extends ResearchRelicItem {
    static final String SATURATION = "saturation";
    static final String LINGERING_PAIN = "lingering_pain";
    static final String LOOT_CHANCE = "loot_chance";
    static final String STEAL_CHANCE = "steal_chance";
    static final String STEAL_AMOUNT = "steal_amount";
    static final String LEECH_CHANCE = "leech_chance";
    static final String LEECH_HEALING = "leech_healing";
    static final String FIFTH_STRIKE = "fifth_strike";
    static final String TORMENT = "torment";
    static final String SOUL_THRESHOLD = "soul_threshold";
    static final String HEALTH_THRESHOLD = "health_threshold";
    static final String DAMAGE = "damage";
    static final String SHOCKWAVE = "shockwave";
    static final String RELEASE = "release";

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(LOOT_CHANCE, 15, 18, 30);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(STEAL_CHANCE, 10, 12, 25))
                .stat(stat(STEAL_AMOUNT, 10, 13, 25))
                .stat(stat(LEECH_CHANCE, 5, 7, 15))
                .stat(stat(LEECH_HEALING, 1, 2, 6))
                .rankModifier(1, SATURATION)
                .rankModifier(5, FIFTH_STRIKE);
    }

    @Override
    AbilitiesTemplate.AbilitiesTemplateBuilder abilities() {
        return super.abilities().ability(upgradeableAbility(TORMENT)
                .stat(stat(SOUL_THRESHOLD, 300, 270, 150))
                .stat(stat(HEALTH_THRESHOLD, 40, 36, 20))
                .stat(stat(DAMAGE, 2, 3, 8))
                .rankModifier(3, LINGERING_PAIN)
                .rankModifier(5, SHOCKWAVE)
                .experienceSources(ExperienceSourcesTemplate.builder().source(RELEASE).build())
                .build());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        int percent = (int) Math.floor(AbsorptionRing.state(stack).charge() * 100);
        lines.add(Component.translatable("item.relicgoety.absorption_ring.charge", percent));
    }
}
