package com.example.learningbook.item;

import com.example.learningbook.LearningBookMod;
import java.util.function.Predicate;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;

/**
 * Кристальный лук. Стреляет обычными стрелами (без каких-либо доп. эффектов) и кристальными стрелами
 * (с эффектами). Кристальные стрелы НЕ входят в тег minecraft:arrows, поэтому обычные луки, арбалеты и
 * раздатчики их не принимают.
 */
public class CrystalBowItem extends BowItem {
    public CrystalBowItem(Settings settings) {
        super(settings);
    }

    @Override
    public Predicate<ItemStack> getProjectiles() {
        return stack -> stack.isIn(ItemTags.ARROWS) || stack.isOf(LearningBookMod.CRYSTAL_ARROW);
    }
}
