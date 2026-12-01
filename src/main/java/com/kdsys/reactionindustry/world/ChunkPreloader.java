package com.kdsys.reactionindustry.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;

import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 区块预加载：玩家周围半径内的区块会被提前加载（必要时生成），
 * 配合「实体渲染距离」让远处区块里的生物 / 掉落物 / 模组机器不会因为
 * 区块还没加载而根本不出现，同时减少走动时突然卡顿。
 *
 * <p>每刻只处理一个区块，玩家跨区块时重新排队；半径 0 表示关闭。</p>
 */
public class ChunkPreloader {

    private static final int CHUNKS_PER_TICK = 1;

    private final Map<Integer, Task> tasks = new HashMap<Integer, Task>();

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return;
        }

        int radius = RIOptions.chunkPreloadRadius();
        if (radius <= 0) {
            tasks.clear();
            return;
        }

        Set<Integer> seen = new HashSet<Integer>();
        for (WorldServer world : server.worldServers) {
            if (world == null) {
                continue;
            }
            for (Object obj : world.playerEntities) {
                if (obj instanceof EntityPlayerMP) {
                    EntityPlayerMP player = (EntityPlayerMP) obj;
                    seen.add(player.getEntityId());
                    process(world, player, radius);
                }
            }
        }

        tasks.keySet().retainAll(seen);
    }

    private void process(WorldServer world, EntityPlayerMP player, int radius) {
        int centerX = MathHelper.floor_double(player.posX) >> 4;
        int centerZ = MathHelper.floor_double(player.posZ) >> 4;
        int dimension = world.provider.dimensionId;

        Task task = tasks.get(player.getEntityId());
        if (task == null || !task.matches(dimension, centerX, centerZ, radius)) {
            task = new Task(dimension, centerX, centerZ, radius);
            collect(task, world);
            tasks.put(player.getEntityId(), task);
        }

        int processed = 0;
        while (processed < CHUNKS_PER_TICK && !task.queue.isEmpty()) {
            long packed = task.queue.poll();
            int chunkX = (int) (packed >> 32);
            int chunkZ = (int) packed;

            if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                world.getChunkFromChunkCoords(chunkX, chunkZ);
                task.loaded++;
            }
            processed++;
        }

        if (task.queue.isEmpty() && !task.announced) {
            task.announced = true;
            if (task.loaded > 0) {
                String message = "区块预加载完成：新加载 " + task.loaded + " 个区块（半径 " + radius + " 区块）";
                player.addChatMessage(new ChatComponentText("[HashUP] " + message));
                System.out.println("[HashUP] " + message + "，玩家=" + player.getCommandSenderName());
            }
        }
    }

    private void collect(Task task, WorldServer world) {
        for (int dx = -task.radius; dx <= task.radius; dx++) {
            for (int dz = -task.radius; dz <= task.radius; dz++) {
                int chunkX = task.centerX + dx;
                int chunkZ = task.centerZ + dz;
                if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                    task.queue.add(((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL));
                }
            }
        }
    }

    private static final class Task {

        private final int dimension;
        private final int centerX;
        private final int centerZ;
        private final int radius;
        private final Deque<Long> queue = new ArrayDeque<Long>();

        private int loaded;
        private boolean announced;

        private Task(int dimension, int centerX, int centerZ, int radius) {
            this.dimension = dimension;
            this.centerX = centerX;
            this.centerZ = centerZ;
            this.radius = radius;
        }

        private boolean matches(int dimension, int centerX, int centerZ, int radius) {
            return this.dimension == dimension && this.centerX == centerX
                && this.centerZ == centerZ && this.radius == radius;
        }
    }
}
