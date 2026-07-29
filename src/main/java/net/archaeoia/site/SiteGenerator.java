package net.archaeoia.site;

import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Random;

public class SiteGenerator {

    private static final Random RANDOM = new Random();

    public static SiteType getRandomSiteType() {
        SiteType[] types = SiteType.values();
        return types[RANDOM.nextInt(types.length)];
    }

    public static void populateExcavationBlock(Level world, BlockPos pos, ExcavationBlockEntity entity, SiteType siteType, int depth) {
        entity.setSiteType(siteType);
        entity.setLayerDepth(depth);

        float chance = Math.max(0.60f, siteType.getFindDensity());
        if (RANDOM.nextFloat() < chance) {
            String findId = selectFindForSiteType(siteType, depth);
            boolean isFragile = RANDOM.nextFloat() < siteType.getDefaultFragility();
            entity.setEmbeddedFind(findId, isFragile);
        }

        if (RANDOM.nextFloat() < 0.20f) {
            entity.setFeatureId("feature_" + siteType.getId() + "_" + (depth / 2));
        }

        entity.setChanged();
    }

    private static String selectFindForSiteType(SiteType type, int depth) {
        int roll = RANDOM.nextInt(4);
        if (roll == 0) {
            return "archaeoia:animal_bone";
        } else if (roll == 1) {
            return "archaeoia:pottery_sherd";
        } else if (roll == 2) {
            return "archaeoia:bronze_pin";
        } else {
            return "archaeoia:flint_debitage";
        }
    }
}
