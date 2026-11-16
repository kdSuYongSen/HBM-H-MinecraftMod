package api.hbm.tile;

import com.hbm.util.Compat;
import com.hbm.util.Tuple;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface ILoadedTile {
   boolean isLoaded();

   public static class TileAccessCache {
      public static Map<Tuple.Quartet, ILoadedTile.TileAccessCache> cache = new HashMap<>();
      public static int NULL_CACHE = 20;
      public static int NONNULL_CACHE = 60;
      public TileEntity tile;
      public long expiresOn;
      public static Tuple.Quartet publicCumRag = new Tuple.Quartet<>(0, 0, 0, 0);

      public TileAccessCache(TileEntity tile, long expiresOn) {
         this.tile = tile;
         this.expiresOn = expiresOn;
      }

      public boolean hasExpired(long worldTime) {
         if (this.tile != null && this.tile.isInvalid()) {
            return true;
         } else {
            return worldTime >= this.expiresOn ? true : this.tile instanceof ILoadedTile && !((ILoadedTile)this.tile).isLoaded();
         }
      }

      public static TileEntity getTileOrCache(World world, int x, int y, int z) {
         publicCumRag.mangle(x, y, z, world.provider.dimensionId);
         ILoadedTile.TileAccessCache cache = ILoadedTile.TileAccessCache.cache.get(publicCumRag);
         if (cache != null && !cache.hasExpired(world.getTotalWorldTime())) {
            return cache.tile;
         } else {
            TileEntity tile = Compat.getTileStandard(world, x, y, z);
            cache = new ILoadedTile.TileAccessCache(tile, world.getTotalWorldTime() + (tile == null ? NULL_CACHE : NONNULL_CACHE));
            ILoadedTile.TileAccessCache.cache.put(publicCumRag.clone(), cache);
            return tile;
         }
      }
   }
}
