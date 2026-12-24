package com.aquariusnetwork.abmbridge;

import com.zenith.cache.data.entity.Entity;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.TextureModel;
import org.geysermc.mcprotocollib.auth.texture.TextureType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim;

/** The parts of the feed that differ between Minecraft versions: ZenithProxy 26.x. */
public final class McCompat {
    private McCompat() {}

    /** First entity metadata index above the ones every entity has. */
    private static final int ENTITY_OWN = 8;
    /** First index above the ones every mob has. */
    private static final int MOB_OWN = 16;

    /** Item shown by a dropped item or an item frame. */
    public static ItemStack item(final Entity e) {
        return first(e, ENTITY_OWN, MetadataTypes.ITEM_STACK) instanceof ItemStack s ? s : null;
    }

    /** Rotation of the item in an item frame, 0..7. */
    public static Integer frameRotation(final Entity e) {
        return first(e, ENTITY_OWN, MetadataTypes.INT) instanceof Integer i ? i : null;
    }

    public static Integer slimeSize(final Entity e) {
        return first(e, MOB_OWN, MetadataTypes.INT) instanceof Integer i ? i : null;
    }

    public static Integer experience(final Entity e) {
        return first(e, ENTITY_OWN, MetadataTypes.INT) instanceof Integer i ? i : null;
    }

    /** {skin texture hash, "slim"/"wide"}, or null without a skin. */
    public static String[] skin(final GameProfile p) {
        final var t = p.getTexture(TextureType.SKIN, false);
        if (t == null || t.getHash() == null) return null;
        return new String[] {t.getHash(), t.getModel() == TextureModel.SLIM ? "slim" : "wide"};
    }

    public static String trimMaterial(final ArmorTrim.TrimMaterial m) {
        final String id = m.paletteId();
        return id == null ? null : id.substring(id.lastIndexOf('/') + 1);
    }

    /** Value of the lowest metadata entry of {@code type} at or above {@code from}: the indexes move between versions. */
    private static Object first(final Entity e, final int from, final MetadataType<?> type) {
        EntityMetadata<?, ?> best = null;
        for (final EntityMetadata<?, ?> m : e.getMetadata().values()) {
            if (m.getId() >= from && m.getType() == type && (best == null || m.getId() < best.getId())) best = m;
        }
        return best == null ? null : best.getValue();
    }
}
