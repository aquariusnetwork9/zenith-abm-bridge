package com.aquariusnetwork.abmbridge;

import com.zenith.cache.data.entity.Entity;
import com.zenith.cache.data.entity.EntityExperienceOrb;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim;

/** The parts of the feed that differ between Minecraft versions: ZenithProxy 1.21.4. */
public final class McCompat {
    private McCompat() {}

    /** Item shown by a dropped item or an item frame. */
    public static ItemStack item(final Entity e) {
        return e.getMetadataValue(8, MetadataTypes.ITEM, ItemStack.class);
    }

    /** Rotation of the item in an item frame, 0..7. */
    public static Integer frameRotation(final Entity e) {
        return e.getMetadataValue(9, MetadataTypes.INT, Integer.class);
    }

    public static Integer slimeSize(final Entity e) {
        return e.getMetadataValue(16, MetadataTypes.INT, Integer.class);
    }

    public static Integer experience(final Entity e) {
        return e instanceof EntityExperienceOrb orb ? orb.getExp() : null;
    }

    /** {skin texture hash, "slim"/"wide"}, or null without a skin. */
    public static String[] skin(final GameProfile p) {
        final var t = p.getTexture(GameProfile.TextureType.SKIN, false);
        if (t == null || t.getHash() == null) return null;
        return new String[] {t.getHash(), t.getModel() == GameProfile.TextureModel.SLIM ? "slim" : "wide"};
    }

    public static String trimMaterial(final ArmorTrim.TrimMaterial m) {
        return m.assetName();
    }
}
