package api.hbm.energymk2;

import com.hbm.interfaces.NotableComments;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PowerNetProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraft.world.World;

@NotableComments
public class Nodespace {
   public static final PowerNetProvider THE_POWER_PROVIDER = new PowerNetProvider();

   @Deprecated
   public static Nodespace.PowerNode getNode(World world, int x, int y, int z) {
      return (Nodespace.PowerNode)UniNodespace.getNode(world, x, y, z, THE_POWER_PROVIDER);
   }

   @Deprecated
   public static void createNode(World world, Nodespace.PowerNode node) {
      UniNodespace.createNode(world, node);
   }

   @Deprecated
   public static void destroyNode(World world, int x, int y, int z) {
      UniNodespace.destroyNode(world, x, y, z, THE_POWER_PROVIDER);
   }

   @NotableComments
   public static class PowerNode extends GenNode<PowerNetMK2> {
      public PowerNode(BlockPos... positions) {
         super(Nodespace.THE_POWER_PROVIDER, positions);
      }

      public Nodespace.PowerNode setConnections(DirPos... connections) {
         super.setConnections(connections);
         return this;
      }
   }
}
