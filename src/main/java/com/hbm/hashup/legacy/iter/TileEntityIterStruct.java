package com.hbm.hashup.legacy.iter;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.legacy.fusion.FusionContent;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 结构核心（{@code struct_iter_core}）的 TE：X5491 的 {@code TileEntityITERStruct}，1:1。
 *
 * <p>
 * 玩家的玩法流程原样保留：先用导体 / 中心 / 电机 / 强化玻璃把 15×15×5 的壳体搭出来，
 * 最底层正中放这个结构核心；核心每 20 tick 校验一次整圈壳体，通过后就把自己换成
 * 反应堆本体（{@code iter}），并清空内部 5×5×3 的空腔。
 * </p>
 *
 * <p>
 * 与上游的唯一差异：上游要求导体的元数据为 1（"welded" 变体），
 * 本工程移植的旧聚变导体没有这个变体，所以只比对方块本身。
 * </p>
 */
public class TileEntityIterStruct extends TileEntity {

    /** 3 层不重复的壳体布局，按 {@code ly = y > 2 ? 4 - y : y} 镜像成 5 层。 */
    public static final int[][][] layout = new int[][][] {

        new int[][] {
            new int[] {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            new int[] {0,0,0,0,0,1,1,1,1,1,0,0,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,1,1,0,0,0,0,0,1,1,0,0,0},
            new int[] {0,0,1,1,0,0,0,0,0,0,0,1,1,0,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,3,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,0,1,1,0,0,0,0,0,0,0,1,1,0,0},
            new int[] {0,0,0,1,1,0,0,0,0,0,1,1,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,0,0,1,1,1,1,1,0,0,0,0,0},
            new int[] {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
        },
        new int[][] {
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0},
            new int[] {0,0,0,0,1,1,0,0,0,1,1,0,0,0,0},
            new int[] {0,0,0,1,0,0,0,0,0,0,0,1,0,0,0},
            new int[] {0,0,1,0,0,1,1,1,1,1,0,0,1,0,0},
            new int[] {0,1,0,0,1,0,2,2,2,0,1,0,0,1,0},
            new int[] {0,1,0,1,0,2,0,2,0,2,0,1,0,1,0},
            new int[] {1,0,0,1,2,0,0,2,0,0,2,1,0,0,1},
            new int[] {1,0,0,1,2,2,2,3,2,2,2,1,0,0,1},
            new int[] {1,0,0,1,2,0,0,2,0,0,2,1,0,0,1},
            new int[] {0,1,0,1,0,2,0,2,0,2,0,1,0,1,0},
            new int[] {0,1,0,0,1,0,2,2,2,0,1,0,0,1,0},
            new int[] {0,0,1,0,0,1,1,1,1,1,0,0,1,0,0},
            new int[] {0,0,0,1,0,0,0,0,0,0,0,1,0,0,0},
            new int[] {0,0,0,0,1,1,0,0,0,1,1,0,0,0,0},
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0}
        },
        new int[][] {
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0},
            new int[] {0,0,0,0,1,1,0,0,0,1,1,0,0,0,0},
            new int[] {0,0,0,4,0,0,0,0,0,0,0,4,0,0,0},
            new int[] {0,0,4,0,0,1,1,1,1,1,0,0,4,0,0},
            new int[] {0,1,0,0,1,0,2,2,2,0,1,0,0,1,0},
            new int[] {0,1,0,1,0,2,0,0,0,2,0,1,0,1,0},
            new int[] {1,0,0,1,2,0,0,0,0,0,2,1,0,0,1},
            new int[] {1,0,0,1,2,0,0,3,0,0,2,1,0,0,1},
            new int[] {1,0,0,1,2,0,0,0,0,0,2,1,0,0,1},
            new int[] {0,1,0,1,0,2,0,0,0,2,0,1,0,1,0},
            new int[] {0,1,0,0,1,0,2,2,2,0,1,0,0,1,0},
            new int[] {0,0,4,0,0,1,1,1,1,1,0,0,4,0,0},
            new int[] {0,0,0,4,0,0,0,0,0,0,0,4,0,0,0},
            new int[] {0,0,0,0,1,1,0,0,0,1,1,0,0,0,0},
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0}
        }
    };

    /** 碰撞/填充掩码：机器本体要占满这一整块。 */
    public static final int[][][] collisionMask = new int[][][] {

        new int[][] {
            new int[] {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            new int[] {0,0,0,0,0,1,1,1,1,1,0,0,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,1,1,0,0,0,0,0,1,1,0,0,0},
            new int[] {0,0,1,1,0,0,0,0,0,0,0,1,1,0,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,3,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,1,1,0,0,0,0,0,0,0,0,0,1,1,0},
            new int[] {0,0,1,1,0,0,0,0,0,0,0,1,1,0,0},
            new int[] {0,0,0,1,1,0,0,0,0,0,1,1,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,0,0,1,1,1,1,1,0,0,0,0,0},
            new int[] {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
        },
        new int[][] {
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,1,1,1,1,1,1,1,1,1,0,0,0},
            new int[] {0,0,1,1,1,1,1,1,1,1,1,1,1,0,0},
            new int[] {0,1,1,1,1,0,2,2,2,0,1,1,1,1,0},
            new int[] {0,1,1,1,0,2,0,0,0,2,0,1,1,1,0},
            new int[] {1,1,1,1,2,0,0,0,0,0,2,1,1,1,1},
            new int[] {1,1,1,1,2,0,0,3,0,0,2,1,1,1,1},
            new int[] {1,1,1,1,2,0,0,0,0,0,2,1,1,1,1},
            new int[] {0,1,1,1,0,2,0,0,0,2,0,1,1,1,0},
            new int[] {0,1,1,1,1,0,2,2,2,0,1,1,1,1,0},
            new int[] {0,0,1,1,1,1,1,1,1,1,1,1,1,0,0},
            new int[] {0,0,0,1,1,1,1,1,1,1,1,1,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0}
        },
        new int[][] {
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,1,1,1,1,1,1,1,1,1,0,0,0},
            new int[] {0,0,1,1,1,1,1,1,1,1,1,1,1,0,0},
            new int[] {0,1,1,1,1,1,1,1,1,1,1,1,1,1,0},
            new int[] {0,1,1,1,1,1,1,1,1,1,1,1,1,1,0},
            new int[] {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            new int[] {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            new int[] {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            new int[] {0,1,1,1,1,1,1,1,1,1,1,1,1,1,0},
            new int[] {0,1,1,1,1,1,1,1,1,1,1,1,1,1,0},
            new int[] {0,0,1,1,1,1,1,1,1,1,1,1,1,0,0},
            new int[] {0,0,0,1,1,1,1,1,1,1,1,1,0,0,0},
            new int[] {0,0,0,0,1,1,1,1,1,1,1,0,0,0,0},
            new int[] {0,0,0,0,0,0,1,1,1,0,0,0,0,0,0}
        }
    };

    int age;

    /**
     * 全息预览开关（投影器右键切换）。
     *
     * <p>
     * 服务端改完 {@code markBlockForUpdate}，客户端靠 {@link #getDescriptionPacket()} 拿到状态。
     * 这个字段只在核心存在期间有意义——壳体建成、核心变成本体之后，全息自然就没了。
     * </p>
     */
    public boolean hologram;

    public void toggleHologram() {
        this.hologram = !this.hologram;
        if (this.worldObj != null && !this.worldObj.isRemote) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("hologram", this.hologram);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.hologram = nbt.getBoolean("hologram");
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setBoolean("hologram", this.hologram);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        this.hologram = pkt.func_148857_g().getBoolean("hologram");
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote) {
            return;
        }

        this.age++;
        if (this.age < 20) {
            return;
        }
        this.age = 0;

        // 校验整圈壳体
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < layout[0].length; x++) {
                for (int z = 0; z < layout[0][0].length; z++) {
                    int ly = y > 2 ? 4 - y : y;
                    int width = 7;

                    if (x == width && y == 0 && z == width) {
                        continue;
                    }

                    int b = layout[ly][x][z];
                    Block block = this.worldObj.getBlock(this.xCoord + x - width, this.yCoord + y, this.zCoord + z - width);

                    switch (b) {
                        case 1:
                            if (block != FusionContent.conductor) {
                                return;
                            }
                            break;
                        case 2:
                            if (block != FusionContent.center) {
                                return;
                            }
                            break;
                        case 3:
                            if (block != FusionContent.motor) {
                                return;
                            }
                            break;
                        case 4:
                            if (block != ModBlocks.reinforced_glass) {
                                return;
                            }
                            break;
                        default:
                            break;
                    }
                }
            }
        }

        // 内部挖空
        for (int x = -2; x <= 2; x++) {
            for (int y = 1; y <= 3; y++) {
                for (int z = -2; z <= 2; z++) {
                    this.worldObj.setBlockToAir(this.xCoord + x, this.yCoord + y, this.zCoord + z);
                }
            }
        }

        BlockDummyable.safeRem = true;
        this.worldObj.setBlock(this.xCoord, this.yCoord + 2, this.zCoord, IterContent.machine, 12, 3);
        ((BlockIterMachine) IterContent.machine)
            .fillSpace(this.worldObj, this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN, 0);
        BlockDummyable.safeRem = false;
    }

    /**
     * 把反应堆本体还原成壳体方块（上游的 {@code disassemble}，1:1）。
     *
     * <p>
     * 爆炸和主动拆解都走这里：先关掉掉落，再逐格铺回导体/中心/电机/玻璃，
     * 最后把机器本体那几格清掉。
     * </p>
     */
    public static void disassemble(net.minecraft.world.World world, int coreX, int coreY, int coreZ) {
        BlockIterMachine.drop = false;

        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < layout[0].length; x++) {
                for (int z = 0; z < layout[0][0].length; z++) {
                    int ly = y > 2 ? 4 - y : y;
                    int width = 7;

                    if (x == width && y == 0 && z == width) {
                        continue;
                    }

                    int wx = coreX - width + x;
                    int wy = coreY + y - 2;
                    int wz = coreZ - width + z;

                    switch (layout[ly][x][z]) {
                        case 1:
                            world.setBlock(wx, wy, wz, FusionContent.conductor, 1, 3);
                            break;
                        case 2:
                            world.setBlock(wx, wy, wz, FusionContent.center);
                            break;
                        case 3:
                            world.setBlock(wx, wy, wz, FusionContent.motor);
                            break;
                        case 4:
                            world.setBlock(wx, wy, wz, ModBlocks.reinforced_glass);
                            break;
                        default:
                            break;
                    }
                }
            }
        }

        BlockIterMachine.drop = true;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return TileEntity.INFINITE_EXTENT_AABB;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 65536.0D;
    }
}
