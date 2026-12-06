package de.babilon;

import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.world.World;

import java.util.Optional;

/**
 * Ingo, der Haendler. Verkauft Discord, Chips, die Spitzhacke Ingolodon
 * und das Raid-Ticket "Babilon Inversion".
 */
public class IngoEntity extends ShopkeeperEntity {
    public static final int PRICE_DISCORD = 5;
    public static final int PRICE_CHIPS = 2;
    public static final int PRICE_INGOLODON = 22;
    public static final int PRICE_RAID_TICKET = 10;

    public IngoEntity(EntityType<? extends ShopkeeperEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void fillRecipes() {
        add(PRICE_DISCORD, new ItemStack(BabilonExtras.DISCORD));
        add(PRICE_CHIPS, new ItemStack(BabilonExtras.CHIPS));
        add(PRICE_INGOLODON, new ItemStack(BabilonExtras.INGOLODON));
        add(PRICE_RAID_TICKET, new ItemStack(BabilonExtras.BABILON_INVERSION));
    }

    private void add(int emeralds, ItemStack result) {
        TradeOfferList offers = this.getOffers();
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, emeralds), Optional.empty(), result, 999999, 0, 0.0f));
    }
}
