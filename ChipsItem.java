package de.babilon;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

/** Chips: schmecken (fast) gut, tun aber weh. */
public class ChipsItem extends Item {
    public static final float DAMAGE = 4.0f; // 2 Herzen

    public ChipsItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);
        if (!world.isClient) {
            user.damage(world.getDamageSources().magic(), DAMAGE);
        }
        return result;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.babilon.chips.tooltip").formatted(Formatting.RED));
    }
}
