package com.soloskyblock.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cross-server, zero-NMS metadata tag codec for 1.8.8/1.8.9 ItemStacks.
 * Encodes key=value pairs as invisible section-sign hex characters appended to lore,
 * so tags survive inventories, chests, drops, YAML serialization, and any Spigot fork.
 */
public final class ItemTagUtil {

    // Magic prefix decoded to identify a SoloSkyblock metadata line.
    private static final String MARKER = encodeRaw("SB1:");

    private ItemTagUtil() {
    }

    public static String encodeRaw(String plain) {
        byte[] bytes = plain.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder(bytes.length * 4);
        for (byte b : bytes) {
            int hi = (b >> 4) & 0x0F;
            int lo = b & 0x0F;
            sb.append('\u00A7').append(Character.forDigit(hi, 16));
            sb.append('\u00A7').append(Character.forDigit(lo, 16));
        }
        return sb.toString();
    }

    public static String decodeRaw(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            return null;
        }
        if ((encoded.length() & 3) != 0) {
            return null;
        }
        int byteLen = encoded.length() / 4;
        byte[] bytes = new byte[byteLen];
        for (int i = 0; i < byteLen; i++) {
            int base = i * 4;
            if (encoded.charAt(base) != '\u00A7' || encoded.charAt(base + 2) != '\u00A7') {
                return null;
            }
            int hi = Character.digit(encoded.charAt(base + 1), 16);
            int lo = Character.digit(encoded.charAt(base + 3), 16);
            if (hi < 0 || lo < 0) {
                return null;
            }
            bytes[i] = (byte) ((hi << 4) | lo);
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static String encodeTagMap(Map<String, String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        StringBuilder payload = new StringBuilder("SB1:");
        boolean first = true;
        for (Map.Entry<String, String> entry : tags.entrySet()) {
            if (!first) {
                payload.append(';');
            }
            first = false;
            payload.append(escape(entry.getKey())).append('=').append(escape(entry.getValue()));
        }
        return encodeRaw(payload.toString());
    }

    public static Map<String, String> decodeTagLine(String line) {
        if (line == null || !line.startsWith(MARKER)) {
            return Collections.emptyMap();
        }
        String decoded = decodeRaw(line);
        if (decoded == null || !decoded.startsWith("SB1:")) {
            return Collections.emptyMap();
        }
        String body = decoded.substring(4);
        if (body.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> out = new LinkedHashMap<String, String>();
        StringBuilder key = new StringBuilder();
        StringBuilder val = new StringBuilder();
        boolean inKey = true;
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '\\' && i + 1 < body.length()) {
                char next = body.charAt(++i);
                (inKey ? key : val).append(next);
            } else if (c == '=' && inKey) {
                inKey = false;
            } else if (c == ';') {
                if (key.length() > 0) {
                    out.put(key.toString(), val.toString());
                }
                key.setLength(0);
                val.setLength(0);
                inKey = true;
            } else {
                (inKey ? key : val).append(c);
            }
        }
        if (key.length() > 0) {
            out.put(key.toString(), val.toString());
        }
        return out;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == ';' || c == '=') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public static Map<String, String> readTags(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Collections.emptyMap();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return Collections.emptyMap();
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            return Collections.emptyMap();
        }
        for (int i = lore.size() - 1; i >= 0; i--) {
            String line = lore.get(i);
            if (line != null && line.startsWith(MARKER)) {
                return decodeTagLine(line);
            }
        }
        return Collections.emptyMap();
    }

    public static String getTag(ItemStack item, String key) {
        return readTags(item).get(key);
    }

    public static boolean hasTag(ItemStack item, String key) {
        return readTags(item).containsKey(key);
    }

    public static ItemStack setTag(ItemStack item, String key, String value) {
        if (item == null) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        List<String> lore = meta.hasLore() ? new ArrayList<String>(meta.getLore()) : new ArrayList<String>();
        Map<String, String> tags = new LinkedHashMap<String, String>();
        int markerIndex = -1;
        for (int i = lore.size() - 1; i >= 0; i--) {
            String line = lore.get(i);
            if (line != null && line.startsWith(MARKER)) {
                tags.putAll(decodeTagLine(line));
                markerIndex = i;
                break;
            }
        }
        if (value == null) {
            tags.remove(key);
        } else {
            tags.put(key, value);
        }
        if (markerIndex >= 0) {
            lore.remove(markerIndex);
        }
        if (!tags.isEmpty()) {
            lore.add(encodeTagMap(tags));
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack setTags(ItemStack item, Map<String, String> newTags) {
        if (item == null || newTags == null || newTags.isEmpty()) {
            return item;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        List<String> lore = meta.hasLore() ? new ArrayList<String>(meta.getLore()) : new ArrayList<String>();
        Map<String, String> tags = new LinkedHashMap<String, String>();
        int markerIndex = -1;
        for (int i = lore.size() - 1; i >= 0; i--) {
            String line = lore.get(i);
            if (line != null && line.startsWith(MARKER)) {
                tags.putAll(decodeTagLine(line));
                markerIndex = i;
                break;
            }
        }
        tags.putAll(newTags);
        if (markerIndex >= 0) {
            lore.remove(markerIndex);
        }
        lore.add(encodeTagMap(tags));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public static List<String> stripTagLine(List<String> lore) {
        if (lore == null || lore.isEmpty()) {
            return new ArrayList<String>();
        }
        List<String> clean = new ArrayList<String>(lore.size());
        for (String line : lore) {
            if (line == null || !line.startsWith(MARKER)) {
                clean.add(line);
            }
        }
        return clean;
    }

    public static String getSkyblockId(ItemStack item) {
        return getTag(item, "sb_id");
    }

    public static String getReforge(ItemStack item) {
        return getTag(item, "sb_reforge");
    }
}
