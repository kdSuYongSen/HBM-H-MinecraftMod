package com.hbm.tileentity.network;

import com.hbm.entity.item.EntityRequestDrone;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerDroneDock;
import com.hbm.inventory.gui.GUIDroneDock;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemDrone;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.HashedSet;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class TileEntityDroneDock extends TileEntityRequestNetworkContainer implements IGUIProvider {
   public static final int pathingDepth = 10;

   public TileEntityDroneDock() {
      super(9);
   }

   @Override
   public String getName() {
      return "container.droneDock";
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 20L == 0L && this.hasDrone()) {
         HashedSet<RequestNetwork.PathNode> localNodes = getAllLocalNodes(this.worldObj, this.xCoord, this.zCoord, 5);
         List<RequestNetwork.RequestNode> requests = new ArrayList<>();
         List<RequestNetwork.OfferNode> offers = new ArrayList<>();

         for (RequestNetwork.PathNode local : localNodes) {
            if (local instanceof RequestNetwork.RequestNode) {
               requests.add((RequestNetwork.RequestNode)local);
            }

            if (local instanceof RequestNetwork.OfferNode) {
               offers.add((RequestNetwork.OfferNode)local);
            }
         }

         label67:
         for (int i = 0; i < 5; i++) {
            Collections.shuffle(requests);
            Collections.shuffle(offers);
            RequestNetwork.RequestNode firstRequest = null;

            for (RequestNetwork.RequestNode request : requests) {
               if (request.active && !request.request.isEmpty()) {
                  firstRequest = request;
                  break;
               }
            }

            if (firstRequest != null) {
               RequestNetwork.PathNode own = localNodes.getMap().get(new BlockPos(this.xCoord, this.yCoord + 1, this.zCoord).hashCode());
               RecipesCommon.AStack requestx = firstRequest.request.get(this.worldObj.rand.nextInt(firstRequest.request.size()));

               for (RequestNetwork.OfferNode offer : offers) {
                  for (ItemStack stack : offer.offer) {
                     if (offer.active && stack != null && requestx.matchesRecipe(stack, true)) {
                        if (this.tryEmbark(own, firstRequest, offer, requestx, localNodes)) {
                           return;
                        }
                        continue label67;
                     }
                  }
               }
            }
         }
      }
   }

   public boolean tryEmbark(
      RequestNetwork.PathNode dock, RequestNetwork.RequestNode request, RequestNetwork.OfferNode offer, RecipesCommon.AStack item, HashedSet localNodes
   ) {
      List<RequestNetwork.PathNode> dockToOffer = this.generatePath(dock, offer, localNodes);
      if (dockToOffer == null) {
         return false;
      } else {
         List<RequestNetwork.PathNode> offerToRequest = this.generatePath(offer, request, localNodes);
         if (offerToRequest == null) {
            return false;
         } else {
            List<RequestNetwork.PathNode> requestToDock = this.generatePath(request, dock, localNodes);
            if (requestToDock == null) {
               return false;
            } else {
               for (int i = 0; i < this.slots.length; i++) {
                  ItemStack stack = this.slots[i];
                  if (stack != null && stack.getItem() == ModItems.drone && stack.getItemDamage() == ItemDrone.EnumDroneType.REQUEST.ordinal()) {
                     this.decrStackSize(i, 1);
                     break;
                  }
               }

               EntityRequestDrone drone = new EntityRequestDrone(this.worldObj);
               drone.setPosition(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5);

               for (RequestNetwork.PathNode node : dockToOffer) {
                  drone.program.add(node.pos);
               }

               drone.program.add(offer.pos);
               drone.program.add(item);

               for (RequestNetwork.PathNode node : offerToRequest) {
                  drone.program.add(node.pos);
               }

               drone.program.add(request.pos);
               drone.program.add(EntityRequestDrone.DroneProgram.UNLOAD);

               for (RequestNetwork.PathNode node : requestToDock) {
                  drone.program.add(node.pos);
               }

               drone.program.add(dock.pos);
               drone.program.add(EntityRequestDrone.DroneProgram.DOCK);
               this.worldObj.spawnEntityInWorld(drone);
               this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.storageOpen", 2.0F, 1.0F);
               return true;
            }
         }
      }
   }

   public List<RequestNetwork.PathNode> generatePath(RequestNetwork.PathNode start, RequestNetwork.PathNode end, HashedSet<RequestNetwork.PathNode> localNodes) {
      List<List<RequestNetwork.PathNode>> paths = new ArrayList<>();
      List<RequestNetwork.PathNode> init = new ArrayList<>();
      init.add(start);
      paths.add(init);

      label39:
      for (int i = 0; i < 10; i++) {
         int iterationBrake = 1000;
         List<List<RequestNetwork.PathNode>> newPaths = new ArrayList<>();

         for (List<RequestNetwork.PathNode> oldPath : paths) {
            for (RequestNetwork.PathNode connectedUnsafe : oldPath.get(oldPath.size() - 1).reachableNodes) {
               RequestNetwork.PathNode connectedSafe = localNodes.getMap().get(connectedUnsafe.hashCode());
               if (connectedSafe != null) {
                  List<RequestNetwork.PathNode> newPath = new ArrayList<>();
                  newPath.addAll(oldPath);
                  if (connectedSafe.hashCode() == end.hashCode()) {
                     newPath.remove(0);
                     return newPath;
                  }

                  newPath.add(connectedSafe);
                  newPaths.add(newPath);
               }

               if (--iterationBrake <= 0) {
                  continue label39;
               }
            }
         }

         paths = newPaths;
      }

      return null;
   }

   public boolean hasDrone() {
      for (int i = 0; i < this.slots.length; i++) {
         ItemStack stack = this.slots[i];
         if (stack != null && stack.getItem() == ModItems.drone && stack.getItemDamage() == ItemDrone.EnumDroneType.REQUEST.ordinal()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerDroneDock(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIDroneDock(player.inventory, this);
   }

   @Override
   public RequestNetwork.PathNode createNode(BlockPos pos) {
      return new RequestNetwork.PathNode(pos, this.reachableNodes);
   }
}
