package de.babilon;

import net.minecraft.block.Block;
import net.minecraft.item.Items;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

/** Werkzeugmaterial der Spitzhacke "Ingolodon" (staerker als Diamant, ungefaehr Netherite). */
public enum IngolodonMaterial implements ToolMaterial {
    INSTANCE;

    @Override public int getDurability() { return 3000; }
    @Override public float getMiningSpeedMultiplier() { return 10.0f; }
    @Override public float getAttackDamage() { return 5.0f; }
    @Override public TagKey<Block> getInverseTag() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
    @Override public int getEnchantability() { return 22; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.ofItems(Items.EMERALD); }
}
