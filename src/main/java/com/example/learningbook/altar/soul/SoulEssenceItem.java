package com.example.learningbook.altar.soul;

import com.example.learningbook.altar.AltarItems;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/** Physical soul: one stack = N souls of the type stored in NBT key "Soul". */
public class SoulEssenceItem extends Item implements SoulCarrier {
    public static final String KEY = "Soul";

    public SoulEssenceItem(Settings settings) {
        super(settings);
    }

    public static ItemStack create(SoulType type, int count) {
        return create(type.id(), count);
    }

    public static ItemStack create(Identifier type, int count) {
        ItemStack s = new ItemStack(AltarItems.SOUL_ESSENCE, count);
        s.getOrCreateNbt().putString(KEY, type.toString());
        return s;
    }

    public static Identifier typeId(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        Identifier id = nbt == null ? null : Identifier.tryParse(nbt.getString(KEY));
        return id != null ? id : SoulTypes.EMBER.id();
    }

    public static int colorOf(ItemStack stack) {
        return SoulTypes.getOrUnknown(typeId(stack)).color();
    }

    @Override
    public Text getName(ItemStack stack) {
        SoulType t = SoulTypes.getOrUnknown(typeId(stack));
        return Text.translatable("item.learningbook.soul_essence.typed", Text.translatable(t.translationKey()));
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        SoulType t = SoulTypes.getOrUnknown(typeId(stack));
        tooltip.add(Text.translatable("tooltip.learningbook.soul_essence").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.learningbook.soul_essence.value", t.depositEnergy()).formatted(Formatting.DARK_AQUA));
    }

    @Override
    public Map<Identifier, Integer> getSouls(ItemStack stack) {
        return Map.of(typeId(stack), stack.getCount());
    }

    @Override
    public int removeSouls(ItemStack stack, Identifier type, int amount) {
        if (!typeId(stack).equals(type)) return 0;
        int n = Math.min(amount, stack.getCount());
        stack.decrement(n);
        return n;
    }
}
