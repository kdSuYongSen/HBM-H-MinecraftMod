package com.hbm.hashup.client;

import org.lwjgl.opengl.GL11;

import com.hbm.hashup.satellite.SatDataCache;
import com.hbm.hashup.satellite.net.SatNetwork;
import com.hbm.hashup.satellite.net.SatQueryPacket;
import com.hbm.items.ISatChip;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTItemControlPacket;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/**
 * 卫星操作接口（{@code item.sat_interface}）的控制面板。
 *
 * <p>
 * 1.0.27_X5768 删掉旧卫星系统时，{@code GUIScreenSatInterface} 和 {@code sat_interface} 物品一起被删了。
 * 这里按现在的卫星系统把面板重做回来：
 * </p>
 * <ul>
 *   <li>贴图沿用旧版 {@code gui_sat_interface.png}（从 X5758 的 jar 取回）；</li>
 *   <li>中间 200×200 区域画服务端传来的 48×48 地表缩略图（每格 8 格方块，未加载区块画深灰）；</li>
 *   <li>面板下方按卫星类型列测量结果：间谍=玩家、深度扫描=矿石统计、雷达=接触实体、窄带/宽带=事件；
 *       不提供这些数据的类型就显示上次指令回执 {@code tx}；</li>
 *   <li>点地图把坐标作为目标下发（{@code NBTItemControlPacket → receiveControl → onCoordAction}）。</li>
 * </ul>
 *
 * <p>
 * 数据由服务端按需采集：打开面板发一次 {@link SatQueryPacket}，之后每 2 秒刷新；客户端只留最新一份
 * （{@link SatDataCache}）。
 * </p>
 */
public class GuiSatInterface extends GuiScreen {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "hbmhashup:textures/gui/gui_sat_interface.png");

    private static final int X_SIZE = 216;
    private static final int Y_SIZE = 216;
    private static final int MAP_OFFSET = 8;
    private static final int MAP_SIZE = 200;
    private static final int MAX_ROWS = 5;
    private static final long REFRESH_MS = 2000L;

    private final EntityPlayer player;
    private final ItemStack device;
    private int guiLeft;
    private int guiTop;
    private int hoverX;
    private int hoverZ;
    private boolean hoverValid;
    private int freq;
    private long lastQuery;

    public GuiSatInterface(EntityPlayer player) {
        this.player = player;
        this.device = player == null ? null : player.getHeldItem();
    }

    @Override
    public void initGui() {
        this.guiLeft = (this.width - X_SIZE) / 2;
        this.guiTop = (this.height - Y_SIZE) / 2;
        this.hoverValid = false;
        this.freq = this.device == null ? 0 : ISatChip.getFreqS(this.device);
        hashup$query();
    }

    @Override
    public void updateScreen() {
        if (System.currentTimeMillis() - this.lastQuery > REFRESH_MS) {
            hashup$query();
        }
    }

    private void hashup$query() {
        this.lastQuery = System.currentTimeMillis();
        SatNetwork.CHANNEL.sendToServer(new SatQueryPacket(this.freq));
    }

    private NBTTagCompound hashup$data() {
        return SatDataCache.get(this.freq);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        this.drawDefaultBackground();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, X_SIZE, Y_SIZE);

        NBTTagCompound data = hashup$data();
        boolean connected = data != null && !data.getBoolean("missing");

        hashup$drawMap(mouseX, mouseY, data);

        String name = connected ? hashup$typeName(data.getString("type")) : tr("hbmhashup.sat.title");
        this.fontRendererObj.drawString(
            "§a" + name + "  §7" + tr("hbmhashup.sat.freq") + "§r §f" + this.freq,
            this.guiLeft,
            this.guiTop - 12,
            0xFFFFFF);

        int y = this.guiTop + Y_SIZE + 4;
        if (!connected) {
            this.fontRendererObj.drawString("§c" + tr("hbmhashup.sat.nosignal"), this.guiLeft, y, 0xFFFFFF);
            return;
        }

        // 状态行：就绪 / 冷却倒计时 / 已用完，附带目标点与条目数
        int status = data.getInteger("status");
        int cool = data.getInteger("cool");
        String statusText;
        if (status == 1) {
            int elapsed = (int) ((System.currentTimeMillis() - SatDataCache.stamp()) / 1000L);
            int remain = Math.max(0, cool - elapsed);
            statusText = "§e" + tr("hbmhashup.sat.cooldown") + " §f" + remain + "s";
        } else if (status == 2) {
            statusText = "§7" + tr("hbmhashup.sat.spent");
        } else {
            statusText = "§a" + tr("hbmhashup.sat.ready");
        }
        this.fontRendererObj.drawString(
            statusText + "  §7" + tr("hbmhashup.sat.target") + "§r §f(" + data.getInteger("cx") + ", "
                + data.getInteger("cz") + ")  §7" + tr("hbmhashup.sat.total") + "§r §f" + data.getInteger("total"),
            this.guiLeft,
            y,
            0xFFFFFF);
        y += 11;

        NBTTagList rows = hashup$rows(data);
        if (rows == null) {
            String tx = data.getString("tx");
            this.fontRendererObj.drawString("§7" + (tx.isEmpty() ? tr("hbmhashup.sat.none") : tx), this.guiLeft, y, 0xFFFFFF);
            return;
        }

        this.fontRendererObj.drawString(
            "§e" + tr(hashup$rowLabel(data)) + " §8(" + rows.tagCount() + ")",
            this.guiLeft,
            y,
            0xFFFFFF);
        y += 11;
        for (int i = 0; i < rows.tagCount() && i < MAX_ROWS; i++) {
            if (y > this.height - 12) {
                break;
            }
            NBTTagCompound row = rows.getCompoundTagAt(i);
            this.fontRendererObj.drawString("§7- " + hashup$rowText(row), this.guiLeft + 4, y, 0xFFFFFF);
            y += 10;
        }
    }

    /** 报告里哪一类是"主列表"，决定标题与排版。 */
    private static String hashup$rowLabel(NBTTagCompound data) {
        if (data.hasKey("players")) {
            return "hbmhashup.sat.players";
        }
        if (data.hasKey("ores")) {
            return "hbmhashup.sat.ores";
        }
        if (data.hasKey("contacts")) {
            return "hbmhashup.sat.contacts";
        }
        if (data.hasKey("events")) {
            return "hbmhashup.sat.events";
        }
        return "hbmhashup.sat.none";
    }

    private static NBTTagList hashup$rows(NBTTagCompound data) {
        String[] keys = { "players", "ores", "contacts", "events" };
        for (String key : keys) {
            if (data.hasKey(key)) {
                return data.getTagList(key, 10);
            }
        }
        return null;
    }

    /** 一行文字：玩家/接触/事件带坐标，矿藏带数量。 */
    private String hashup$rowText(NBTTagCompound row) {
        String name = row.getString("name");
        if (name == null || name.isEmpty()) {
            name = "?";
        }
        if (row.hasKey("count")) {
            String localized = StatCollector.translateToLocal(name + ".name");
            if (localized == null || localized.isEmpty() || localized.equals(name + ".name")) {
                localized = name.startsWith("tile.") ? name.substring(5) : name;
            }
            return "§f" + localized + " §8x" + row.getInteger("count");
        }
        return "§f" + name + " §8(" + row.getInteger("x") + ", " + row.getInteger("z") + ")";
    }

    /** 卫星类型串 → 物品名语言键，标题上显示"间谍卫星"这种名字。 */
    private static String hashup$typeName(String type) {
        String key = "satellite.spy";
        if ("DEPTH_SCANNER".equals(type)) {
            key = "satellite.scanner";
        } else if ("LEO_RADAR".equals(type)) {
            key = "satellite.radar";
        } else if ("NB_RAY_SCANNER".equals(type)) {
            key = "satellite.ray_scan";
        } else if ("UWB_EMISSION_DETECTOR".equals(type)) {
            key = "satellite.detector";
        } else if ("ORBITAL_FUN_PLATFORM_:)".equals(type)) {
            key = "satellite.death_ray";
        } else if ("ORBITAL_TATOO_REMOVER".equals(type)) {
            key = "satellite.precision_laser";
        }
        String localized = StatCollector.translateToLocal("item." + key + ".name");
        return localized == null || localized.isEmpty() ? type : localized;
    }

    /** 贴图自带网格，这里只画地表缩略图 + 玩家位置 + 悬停准星。 */
    private void hashup$drawMap(int mouseX, int mouseY, NBTTagCompound data) {
        int left = this.guiLeft + MAP_OFFSET;
        int top = this.guiTop + MAP_OFFSET;
        int centerX = left + MAP_SIZE / 2;
        int centerY = top + MAP_SIZE / 2;

        this.hoverValid = false;
        if (mouseX >= left && mouseX < left + MAP_SIZE && mouseY >= top && mouseY < top + MAP_SIZE) {
            this.hoverX = (int) Math.floor(this.player.posX) + (mouseX - centerX);
            this.hoverZ = (int) Math.floor(this.player.posZ) + (mouseY - centerY);
            this.hoverValid = true;
        }

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        if (data != null && !data.getBoolean("missing")) {
            int cells = data.getInteger("cells");
            byte[] map = data.getByteArray("map");
            if (cells > 0 && map != null && map.length == cells * cells * 3) {
                float cellSize = (float) MAP_SIZE / cells;
                GL11.glBegin(GL11.GL_QUADS);
                for (int j = 0; j < cells; j++) {
                    for (int i = 0; i < cells; i++) {
                        int idx = (j * cells + i) * 3;
                        GL11.glColor3ub(map[idx], map[idx + 1], map[idx + 2]);
                        float x0 = left + i * cellSize;
                        float y0 = top + j * cellSize;
                        GL11.glVertex2f(x0, y0);
                        GL11.glVertex2f(x0, y0 + cellSize);
                        GL11.glVertex2f(x0 + cellSize, y0 + cellSize);
                        GL11.glVertex2f(x0 + cellSize, y0);
                    }
                }
                GL11.glEnd();
            }
        }

        GL11.glColor4f(0.95F, 0.85F, 0.20F, 0.95F);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(centerX - 2.0F, centerY - 2.0F);
        GL11.glVertex2f(centerX - 2.0F, centerY + 2.0F);
        GL11.glVertex2f(centerX + 2.0F, centerY + 2.0F);
        GL11.glVertex2f(centerX + 2.0F, centerY - 2.0F);
        GL11.glEnd();

        if (this.hoverValid) {
            GL11.glColor4f(0.95F, 0.35F, 0.30F, 0.95F);
            GL11.glLineWidth(1.0F);
            GL11.glBegin(GL11.GL_LINE_LOOP);
            GL11.glVertex2f(mouseX - 4.0F, mouseY - 4.0F);
            GL11.glVertex2f(mouseX - 4.0F, mouseY + 4.0F);
            GL11.glVertex2f(mouseX + 4.0F, mouseY + 4.0F);
            GL11.glVertex2f(mouseX + 4.0F, mouseY - 4.0F);
            GL11.glEnd();
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (button != 0 || this.device == null) {
            return;
        }
        NBTTagCompound data = hashup$data();
        boolean connected = data != null && !data.getBoolean("missing");
        if (!connected || !this.hoverValid) {
            return;
        }

        NBTTagCompound payload = new NBTTagCompound();
        payload.setInteger("x", this.hoverX);
        payload.setInteger("z", this.hoverZ);
        PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(payload));
        this.mc.thePlayer.closeScreen();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static String tr(String key) {
        String value = StatCollector.translateToLocal(key);
        return value == null || value.isEmpty() ? key : value;
    }
}
