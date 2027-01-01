package blockscanner;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.BlockPos;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ScanScreen extends GuiScreen {
    private static final int TOP = 0, LAYER = 1, LIST = 2;
    private static final int MAP_X = 118, MAP_Y = 30;

    private final Scanner scanner;
    private GuiTextField name;
    private int view = TOP;
    private int layer;
    private int page;
    private String info = "Tap the map to inspect a block";

    private DynamicTexture texture;
    private ScanData textureData;
    private int textureVersion = -1;
    private long lastBuild;
    private boolean dirty = true;
    private final List<String> counts = new ArrayList<String>();
    private int mapW, mapH;

    public ScanScreen(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        add(1, 6, 18, 104, "Corner 1 (here)");
        add(2, 6, 39, 104, "Corner 2 (here)");
        add(3, 6, 60, 104, "Start");
        add(4, 6, 81, 104, "Full height: OFF");
        add(5, 6, 102, 104, "View: Top");
        add(6, 6, 123, 51, "Down");
        add(7, 59, 123, 51, "Up");
        add(8, 6, 165, 104, "Save");
        add(9, 6, 186, 104, "Clear");
        name = new GuiTextField(0, fontRendererObj, 7, 145, 102, 16);
        name.setMaxStringLength(32);
        name.setText("scan");
        dirty = true;
    }

    private void add(int id, int x, int y, int w, String text) {
        buttonList.add(new GuiButton(id, x, y, w, 20, text));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 1:
            case 2:
                if (scanner.data != null) {
                    scanner.status = "Press Clear before moving corners";
                } else if (button.id == 1) {
                    scanner.pos1 = new BlockPos(mc.thePlayer);
                } else {
                    scanner.pos2 = new BlockPos(mc.thePlayer);
                }
                break;
            case 3:
                if (scanner.running) scanner.pause();
                else scanner.start();
                break;
            case 4:
                if (scanner.data == null) scanner.fullHeight = !scanner.fullHeight;
                else scanner.status = "Press Clear before changing height";
                break;
            case 5:
                view = (view + 1) % 3;
                page = 0;
                break;
            case 6:
                if (view == LIST) page = Math.max(0, page - 1);
                else layer--;
                break;
            case 7:
                if (view == LIST) page++;
                else layer++;
                break;
            case 8:
                save();
                break;
            case 9:
                scanner.clear();
                break;
            default:
                break;
        }
        dirty = true;
    }

    private void save() {
        if (scanner.data == null) {
            scanner.status = "Nothing to save";
            return;
        }
        try {
            File file = scanner.save(name.getText());
            int missing = scanner.data.columns() - scanner.data.doneColumns;
            scanner.status = "Saved " + file.getName()
                    + (missing > 0 ? " (" + missing + " columns MISSING)" : "");
        } catch (IOException e) {
            scanner.status = "Save failed: " + e.getMessage();
        }
    }

    @Override
    public void updateScreen() {
        name.updateCursorCounter();
    }

    @Override
    protected void keyTyped(char typed, int key) throws IOException {
        if (!name.textboxKeyTyped(typed, key)) super.keyTyped(typed, key);
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        super.mouseClicked(x, y, button);
        name.mouseClicked(x, y, button);
        ScanData d = scanner.data;
        if (d == null || view == LIST || x < MAP_X || y < MAP_Y
                || x >= MAP_X + mapW || y >= MAP_Y + mapH) return;
        int bx = (x - MAP_X) * d.width / mapW;
        int bz = (y - MAP_Y) * d.length / mapH;
        String where = (d.minX + bx) + ", " + (d.minZ + bz);
        if (!d.isDone(bx, bz)) {
            info = where + ": NOT SCANNED";
            return;
        }
        int by = view == LAYER ? layer : highest(d, bx, bz);
        int value = by < 0 ? 0 : d.get(bx, by, bz);
        info = where + (by < 0 ? "" : ", y " + (d.minY + by)) + ": " + blockName(value);
    }

    private static int highest(ScanData d, int x, int z) {
        for (int y = d.height - 1; y >= 0; y--) {
            if (d.get(x, y, z) != 0) return y;
        }
        return -1;
    }

    private static String blockName(int value) {
        if (value == 0) return "Air";
        Block block = Block.getBlockById(value >> 4);
        return block.getLocalizedName() + " (" + (value >> 4) + ":" + (value & 15) + ")";
    }

    /** Rebuilds the preview only when something changed, twice a second at most. */
    private void refresh() {
        ScanData d = scanner.data;
        if (d == null) {
            release();
            return;
        }
        layer = Math.max(0, Math.min(d.height - 1, layer));
        long now = System.currentTimeMillis();
        boolean changed = d != textureData || d.version != textureVersion;
        if (!dirty && (!changed || now - lastBuild < 500L)) return;
        if (d != textureData) {
            release();
            texture = new DynamicTexture(d.width, d.length);
            textureData = d;
        }
        textureVersion = d.version;
        lastBuild = now;
        dirty = false;

        int[] pixels = texture.getTextureData();
        for (int z = 0; z < d.length; z++) {
            for (int x = 0; x < d.width; x++) {
                int color;
                if (!d.isDone(x, z)) {
                    color = 0xFFCC2222;
                } else {
                    int y = view == LAYER ? layer : highest(d, x, z);
                    color = colour(y < 0 ? 0 : d.get(x, y, z));
                }
                pixels[z * d.width + x] = color;
            }
        }
        texture.updateDynamicTexture();
        if (view == LIST) countBlocks(d);
    }

    private static int colour(int value) {
        if (value == 0) return 0xFF101010;
        Block block = Block.getBlockById(value >> 4);
        MapColor map = block.getMapColor(block.getStateFromMeta(value & 15));
        int rgb = map.colorValue == 0 ? 0xBBBBBB : map.colorValue;
        return 0xFF000000 | rgb;
    }

    private void countBlocks(ScanData d) {
        final Map<Integer, Integer> totals = new HashMap<Integer, Integer>();
        for (int y = 0; y < d.height; y++) {
            for (int z = 0; z < d.length; z++) {
                for (int x = 0; x < d.width; x++) {
                    int value = d.get(x, y, z);
                    if (value == 0) continue;
                    Integer old = totals.get(value);
                    totals.put(value, old == null ? 1 : old + 1);
                }
            }
        }
        List<Integer> keys = new ArrayList<Integer>(totals.keySet());
        Collections.sort(keys, new Comparator<Integer>() {
            @Override
            public int compare(Integer a, Integer b) {
                return totals.get(b) - totals.get(a);
            }
        });
        counts.clear();
        for (Integer key : keys) counts.add(totals.get(key) + " x " + blockName(key));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        refresh();
        ((GuiButton) buttonList.get(2)).displayString = scanner.running ? "Pause"
                : scanner.data == null ? "Start" : "Resume";
        ((GuiButton) buttonList.get(3)).displayString =
                "Full height: " + (scanner.fullHeight ? "ON" : "OFF");
        ((GuiButton) buttonList.get(4)).displayString =
                "View: " + (view == TOP ? "Top" : view == LAYER ? "Layer" : "Blocks");

        drawString(fontRendererObj, scanner.status, 6, 6, 0xFFFF55);
        ScanData d = scanner.data;
        if (d == null) {
            drawString(fontRendererObj, "Corner 1: " + text(scanner.pos1), MAP_X, 30, 0xFFFFFF);
            drawString(fontRendererObj, "Corner 2: " + text(scanner.pos2), MAP_X, 42, 0xFFFFFF);
        } else {
            int percent = (int) (100L * d.doneColumns / d.columns());
            String top = percent + "% scanned"
                    + (view == LAYER ? ", layer y " + (d.minY + layer) : "");
            drawString(fontRendererObj, top, MAP_X, 18, 0xFFFFFF);
            if (view == LIST) drawList();
            else drawMap(d);
        }
        name.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawMap(ScanData d) {
        float scale = Math.min((width - MAP_X - 6) / (float) d.width,
                (height - MAP_Y - 26) / (float) d.length);
        mapW = Math.max(1, (int) (d.width * scale));
        mapH = Math.max(1, (int) (d.length * scale));
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.bindTexture(texture.getGlTextureId());
        drawModalRectWithCustomSizedTexture(MAP_X, MAP_Y, 0, 0, mapW, mapH, mapW, mapH);

        int px = (int) Math.floor(mc.thePlayer.posX);
        int pz = (int) Math.floor(mc.thePlayer.posZ);
        int dx = px - d.minX;
        int dz = pz - d.minZ;
        if (dx >= 0 && dz >= 0 && dx < d.width && dz < d.length) { // white dot = you
            int sx = MAP_X + (int) ((dx + 0.5f) * mapW / d.width);
            int sy = MAP_Y + (int) ((dz + 0.5f) * mapH / d.length);
            drawRect(sx - 2, sy - 2, sx + 2, sy + 2, 0xFFFFFFFF);
        }
        drawString(fontRendererObj, info, MAP_X, height - 22, 0xFFFFFF);
        int[] gap = d.nearestMissing(px, pz);
        if (gap != null) {
            drawString(fontRendererObj, "Nearest gap: " + gap[0] + ", " + gap[1],
                    MAP_X, height - 11, 0xFF7777);
        }
    }

    private void drawList() {
        int rows = Math.max(1, (height - MAP_Y - 14) / 10);
        int pages = Math.max(1, (counts.size() + rows - 1) / rows);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < rows && page * rows + i < counts.size(); i++) {
            drawString(fontRendererObj, counts.get(page * rows + i), MAP_X, MAP_Y + i * 10, 0xFFFFFF);
        }
        drawString(fontRendererObj, "Page " + (page + 1) + "/" + pages + " (Down/Up)",
                MAP_X, height - 11, 0xAAAAAA);
    }

    private static String text(BlockPos pos) {
        return pos == null ? "not set" : pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private void release() {
        if (texture != null) texture.deleteGlTexture();
        texture = null;
        textureData = null;
    }

    @Override
    public void onGuiClosed() {
        release();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
