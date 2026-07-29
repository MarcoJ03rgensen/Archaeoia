package net.archaeoia.site;

import net.minecraft.util.StringRepresentable;

public enum SiteType implements StringRepresentable {
    BURIED_RUINS("buried_ruins", "Buried Ruins", 0.35f, 0.05f),
    STONE_AGE("stone_age", "Stone Age Horizon", 0.50f, 0.15f),
    BRONZE_AGE("bronze_age", "Bronze Age Stratification", 0.40f, 0.25f),
    NEOLITHIC_BARROW("neolithic_barrow", "Neolithic Long Barrow", 0.45f, 0.20f),
    ROMAN_VILLA("roman_villa", "Roman Villa Complex", 0.38f, 0.10f),
    IRON_AGE_HILLFORT("iron_age_hillfort", "Iron Age Hillfort", 0.42f, 0.12f),
    UNDERWATER_SHIPWRECK("underwater_shipwreck", "Underwater Shipwreck", 0.30f, 0.30f);

    private final String id;
    private final String displayName;
    private final float findDensity;
    private final float defaultFragility;

    SiteType(String id, String displayName, float findDensity, float defaultFragility) {
        this.id = id;
        this.displayName = displayName;
        this.findDensity = findDensity;
        this.defaultFragility = defaultFragility;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public float getFindDensity() {
        return findDensity;
    }

    public float getDefaultFragility() {
        return defaultFragility;
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }
}
