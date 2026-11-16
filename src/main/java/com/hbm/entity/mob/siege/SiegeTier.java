package com.hbm.entity.mob.siege;

import com.hbm.items.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class SiegeTier {
   public static SiegeTier[] tiers = new SiegeTier[100];
   private static int nextID = 0;
   public static SiegeTier DEFAULT_BUFF;
   public static SiegeTier CLAY;
   public static SiegeTier STONE;
   public static SiegeTier IRON;
   public static SiegeTier SILVER;
   public static SiegeTier GOLD;
   public static SiegeTier DESH;
   public static SiegeTier SCHRAB;
   public static SiegeTier DNT;
   public int id;
   public float dt = 0.0F;
   public float dr = 0.0F;
   public float health = 20.0F;
   public String name = "";
   public float damageMod = 1.0F;
   public float speedMod = 0.0F;
   public boolean fireProof = false;
   public boolean noFall = false;
   public boolean noFriendlyFire = false;
   public List<ItemStack> dropItem = new ArrayList<>();
   public float laserBreak = 0.0F;
   public float laserExplosive = 0.0F;
   public boolean laserIncendiary = false;
   public Consumer<EntityLivingBase> delegate;

   public static int getLength() {
      return nextID;
   }

   public static void registerTiers() {
      DEFAULT_BUFF = new SiegeTier(20.0F, "buff").addDrop(new ItemStack(ModItems.ingot_steel, 1, 0)).setDR(0.2F).setDMG(2.0F).setLaser(0.0F, 0.0F, false);
      CLAY = new SiegeTier(30.0F, "clay").addDrop(new ItemStack(ModItems.ingot_steel, 1, 0)).setDR(0.2F).setDMG(3.0F).setLaser(0.0F, 0.0F, false);
      STONE = new SiegeTier(40.0F, "stone")
         .addDrop(new ItemStack(ModItems.ingot_steel, 1, 0))
         .setDR(0.3F)
         .setDT(1.0F)
         .setFP()
         .setDMG(5.0F)
         .setLaser(0.0F, 0.0F, true);
      IRON = new SiegeTier(50.0F, "iron")
         .addDrop(new ItemStack(ModItems.ingot_steel, 1, 0))
         .setDR(0.3F)
         .setDT(2.0F)
         .setFP()
         .setDMG(7.5F)
         .setFF()
         .setLaser(0.0F, 1.0F, true);
      SILVER = new SiegeTier(70.0F, "silver")
         .addDrop(new ItemStack(ModItems.ingot_steel, 1, 0))
         .setDR(0.5F)
         .setDT(3.0F)
         .setNF()
         .setFP()
         .setDMG(10.0F)
         .setSP(0.5F)
         .setFF()
         .setLaser(0.01F, 1.0F, true);
      GOLD = new SiegeTier(100.0F, "gold")
         .addDrop(new ItemStack(ModItems.ingot_steel, 1, 0))
         .setDR(0.5F)
         .setDT(5.0F)
         .setNF()
         .setFP()
         .setDMG(15.0F)
         .setSP(0.5F)
         .setFF()
         .setLaser(0.02F, 1.5F, true);
      DESH = new SiegeTier(150.0F, "desh")
         .addDrop(new ItemStack(ModItems.ingot_steel, 1, 0))
         .setDR(0.7F)
         .setDT(7.0F)
         .setNF()
         .setFP()
         .setDMG(25.0F)
         .setSP(0.5F)
         .setFF()
         .setLaser(0.05F, 1.5F, true);
      SCHRAB = new SiegeTier(250.0F, "schrab")
         .addDrop(new ItemStack(ModItems.ingot_steel, 1, 0))
         .setDR(0.7F)
         .setDT(10.0F)
         .setNF()
         .setFP()
         .setDMG(50.0F)
         .setSP(1.0F)
         .setFF()
         .setLaser(0.1F, 2.0F, true);
      DNT = new SiegeTier(500.0F, "dnt")
         .addDrop(new ItemStack(ModItems.ingot_steel, 1, 0))
         .setDR(0.9F)
         .setDT(20.0F)
         .setNF()
         .setFP()
         .setDMG(100.0F)
         .setSP(1.0F)
         .setFF()
         .setLaser(0.2F, 2.0F, true);
   }

   public SiegeTier(float baseHealth, String name) {
      this.id = nextID;
      tiers[this.id] = this;
      nextID++;
      this.health = baseHealth;
      this.name = name;
   }

   private SiegeTier setDT(float dt) {
      this.dt = dt;
      return this;
   }

   private SiegeTier setDR(float dr) {
      this.dr = dr;
      return this;
   }

   private SiegeTier setDMG(float dmg) {
      this.damageMod = dmg;
      return this;
   }

   private SiegeTier setSP(float sp) {
      this.speedMod = sp;
      return this;
   }

   private SiegeTier setFP() {
      this.fireProof = true;
      return this;
   }

   private SiegeTier setNF() {
      this.noFall = true;
      return this;
   }

   private SiegeTier setFF() {
      this.noFriendlyFire = true;
      return this;
   }

   private SiegeTier setLaser(float breaking, float explosive, boolean incendiary) {
      this.laserBreak = breaking;
      this.laserExplosive = explosive;
      this.laserIncendiary = incendiary;
      return this;
   }

   private SiegeTier addDrop(ItemStack drop) {
      this.dropItem.add(drop);
      return this;
   }

   public void runDelegate(EntityLivingBase entity) {
      if (this.delegate != null) {
         this.delegate.accept(entity);
      }
   }
}
