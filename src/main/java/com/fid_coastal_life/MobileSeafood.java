package com.fid_coastal_life;

import com.fid_coastal_life.CoastalMobileSeafood.*;

final class MobileSeafood {
    private MobileSeafood() {}

    static void register() {
        CoastalLife.registerMobile("giant_tiger_prawn", "raw_giant_tiger_prawn", Swimmer::new, false, 0.500F, 0.250F, 0.22F, 5);
        CoastalLife.registerMobile("kuruma_prawn", "raw_kuruma_prawn", Swimmer::new, false, 0.450F, 0.250F, 0.21F, 4);
        CoastalLife.registerMobile("whiteleg_shrimp", "raw_whiteleg_shrimp", Swimmer::new, false, 0.420F, 0.240F, 0.19F, 4);
        CoastalLife.registerMobile("northern_shrimp", "raw_northern_shrimp", Swimmer::new, false, 0.360F, 0.240F, 0.18F, 3);
        CoastalLife.registerMobile("japanese_mantis_shrimp", null, BottomCrawler::new, false, 0.560F, 0.290F, 0.19F, 6);
        CoastalLife.registerMobile("peacock_mantis_shrimp", "specimen_peacock_mantis_shrimp", BottomCrawler::new, false, 0.550F, 0.384F, 0.22F, 7);
        CoastalLife.registerMobile("snow_crab", "raw_snow_crab", BottomCrawler::new, true, 0.660F, 0.279F, 0.19F, 9);
        CoastalLife.registerMobile("coconut_crab", "specimen_coconut_crab", DryCrawler::new, true, 0.900F, 0.404F, 0.18F, 13);
        CoastalLife.registerMobile("fiddler_crab", "specimen_fiddler_crab", ShoreCrawler::new, true, 0.420F, 0.240F, 0.25F, 4);
        CoastalLife.registerMobile("hermit_crab", "specimen_hermit_crab", ShoreCrawler::new, true, 0.500F, 0.411F, 0.24F, 5);
        CoastalLife.registerMobile("blue_swimming_crab", "raw_blue_swimming_crab", BottomCrawler::new, true, 0.680F, 0.288F, 0.22F, 8);
        CoastalLife.registerMobile("japanese_spiny_lobster", "raw_japanese_spiny_lobster", BottomCrawler::new, false, 0.610F, 0.379F, 0.17F, 11);
        CoastalLife.registerMobile("ornate_spiny_lobster", "raw_ornate_spiny_lobster", BottomCrawler::new, false, 0.670F, 0.379F, 0.18F, 12);
        CoastalLife.registerMobile("slipper_lobster", "raw_slipper_lobster", BottomCrawler::new, false, 0.660F, 0.240F, 0.16F, 10);
    }
}
