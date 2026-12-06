package de.babilon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Kaempfer des Raids (Dieter, Gabi und Ingo). Ein eigener Typ, damit die
 * Sonderlogik von Gabi (Ein-Schlag-Tod) und die Haendler-Trades nicht greifen.
 * Der Schaden kommt vom Schwert in der Hand (Attribut-Modifier der Waffe).
 */
public class RaidMobEntity extends ShopkeeperEntity {
    public RaidMobEntity(EntityType<? extends ShopkeeperEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder raidAttributes(double health, double baseDamage, double speed) {
        return ShopkeeperEntity.attributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, baseDamage)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 0.4)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        return ActionResult.PASS; // kein Handeln mit Raid-Gegnern
    }

    @Override
    protected void fillRecipes() {
        // keine Trades
    }
}
