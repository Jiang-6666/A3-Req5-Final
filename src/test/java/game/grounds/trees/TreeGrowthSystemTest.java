package game.grounds.trees;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import game.items.fruits.Apple;
import game.items.fruits.YewBerry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for REQ1: Flora II - Attack of the Plants
 * Tests tree growth stages, map-aware behavior, and fruit production
 *
 * @author Student (REQ1 test implementation)
 */
public class TreeGrowthSystemTest {

    private GameMap forestMap;
    private GameMap plainsMap;
    private Location forestLocation;
    private Location plainsLocation;
    private DefaultGroundCreator groundCreator;

    @BeforeEach
    void setUp() throws Exception {
        // Create mock maps for testing
        groundCreator = new DefaultGroundCreator();
        groundCreator.registerGround('.', () -> new MockGround());

        List<String> mapLayout = Arrays.asList(
                ".....",
                ".....",
                "....."
        );

        forestMap = new GameMap("Forest", groundCreator, mapLayout);
        plainsMap = new GameMap("Plains", groundCreator, mapLayout);

        forestLocation = forestMap.at(2, 1);
        plainsLocation = plainsMap.at(2, 1);
    }

    // ========== Test 1: Wild Apple Sprout Growth Stages ==========

    @Test
    @DisplayName("Test 1.1: Wild Apple Sprout - Normal growth on Forest map (3 turns to sapling)")
    void testWildAppleSproutForestNormalGrowth() throws Exception {
        WildAppleSprout sprout = new WildAppleSprout();
        forestLocation.setGround(sprout);

        // Turn 1-2: Should remain sprout
        for (int i = 0; i < 2; i++) {
            forestLocation.tick();
            assertTrue(forestLocation.getGround() instanceof WildAppleSprout,
                    "Should remain sprout before 3 turns");
        }

        // Turn 3: Should become sapling
        forestLocation.tick();
        assertTrue(forestLocation.getGround() instanceof WildAppleSapling,
                "Should become sapling after 3 turns on Forest map");
    }

    @Test
    @DisplayName("Test 1.2: Wild Apple Sprout - Boundary case on Plains map (skips sapling)")
    void testWildAppleSproutPlainsSkipsSapling() throws Exception {
        WildAppleSprout sprout = new WildAppleSprout();
        plainsLocation.setGround(sprout);

        // Tick exactly 3 times (boundary condition)
        for (int i = 0; i < 3; i++) {
            plainsLocation.tick();
        }

        // Should skip sapling and become tree directly
        assertTrue(plainsLocation.getGround() instanceof WildAppleTree,
                "Should skip sapling stage on Plains map");
    }

    @Test
    @DisplayName("Test 1.3: Wild Apple Sprout - Edge case production on Plains (every turn)")
    void testWildAppleSproutPlainsProduction() throws Exception {
        WildAppleSprout sprout = new WildAppleSprout();
        plainsLocation.setGround(sprout);

        // Clear any existing items
        while (!plainsLocation.getItems().isEmpty()) {
            plainsLocation.removeItem(plainsLocation.getItems().get(0));
        }

        // Test first turn (edge case - age 0)
        assertEquals(0, countApplesAround(plainsLocation),
                "Should not produce on turn 0");

        // Turn 1: Should produce
        plainsLocation.tick();
        assertTrue(countApplesAround(plainsLocation) >= 1,
                "Should produce apple on turn 1 on Plains");

        // Turn 2: Should produce again
        plainsLocation.tick();
        assertTrue(countApplesAround(plainsLocation) >= 2,
                "Should produce apple every turn on Plains");
    }

    // ========== Test 2: Wild Apple Sapling Production ==========

    @Test
    @DisplayName("Test 2.1: Wild Apple Sapling - Normal production (every 2 turns)")
    void testWildAppleSaplingNormalProduction() throws Exception {
        WildAppleSapling sapling = new WildAppleSapling();
        forestLocation.setGround(sapling);

        // Turn 1: No production
        forestLocation.tick();
        assertEquals(0, countApplesAround(forestLocation),
                "Should not produce on turn 1");

        // Turn 2: Should produce
        forestLocation.tick();
        assertEquals(1, countApplesAround(forestLocation),
                "Should produce on turn 2");

        // Turn 3: No production
        forestLocation.tick();
        assertEquals(1, countApplesAround(forestLocation),
                "Should not produce on turn 3");
    }

    @Test
    @DisplayName("Test 2.2: Wild Apple Sapling - Boundary growth (5 turns to tree)")
    void testWildAppleSaplingGrowthBoundary() throws Exception {
        WildAppleSapling sapling = new WildAppleSapling();
        forestLocation.setGround(sapling);

        // Turn 1-4: Should remain sapling
        for (int i = 0; i < 4; i++) {
            forestLocation.tick();
            assertTrue(forestLocation.getGround() instanceof WildAppleSapling,
                    "Should remain sapling before 5 turns");
        }

        // Turn 5: Should become tree
        forestLocation.tick();
        assertTrue(forestLocation.getGround() instanceof WildAppleTree,
                "Should become tree after exactly 5 turns");
    }

    @Test
    @DisplayName("Test 2.3: Wild Apple Sapling - Edge case (only exists on Forest map)")
    void testWildAppleSaplingForestOnly() throws Exception {
        // This is tested indirectly - sprouts on Plains skip sapling stage
        WildAppleSprout sprout = new WildAppleSprout();
        plainsLocation.setGround(sprout);

        // After 3 turns, should be tree, not sapling
        for (int i = 0; i < 3; i++) {
            plainsLocation.tick();
        }

        assertFalse(plainsLocation.getGround() instanceof WildAppleSapling,
                "Sapling stage should be skipped on Plains map");
        assertTrue(plainsLocation.getGround() instanceof WildAppleTree,
                "Should go directly to tree on Plains map");
    }

    // ========== Test 3: Wild Apple Tree Production ==========

    @Test
    @DisplayName("Test 3.1: Wild Apple Tree - Normal production (every 3 turns)")
    void testWildAppleTreeNormalProduction() throws Exception {
        WildAppleTree tree = new WildAppleTree();
        forestLocation.setGround(tree);

        // Turn 1-2: No production
        for (int i = 1; i <= 2; i++) {
            forestLocation.tick();
            assertEquals(0, countApplesAround(forestLocation),
                    "Should not produce before turn 3");
        }

        // Turn 3: Should produce
        forestLocation.tick();
        assertEquals(1, countApplesAround(forestLocation),
                "Should produce on turn 3");
    }

    @Test
    @DisplayName("Test 3.2: Wild Apple Tree - Boundary case (exactly every 3 turns)")
    void testWildAppleTreeProductionBoundary() throws Exception {
        WildAppleTree tree = new WildAppleTree();
        forestLocation.setGround(tree);

        // Test production at turns 3, 6, 9
        int expectedApples = 0;
        for (int turn = 1; turn <= 9; turn++) {
            forestLocation.tick();
            if (turn % 3 == 0) {
                expectedApples++;
                assertEquals(expectedApples, countApplesAround(forestLocation),
                        "Should produce exactly at turn " + turn);
            }
        }
    }

    @Test
    @DisplayName("Test 3.3: Wild Apple Tree - Edge case (consistent on both maps)")
    void testWildAppleTreeConsistentBehavior() throws Exception {
        WildAppleTree forestTree = new WildAppleTree();
        WildAppleTree plainsTree = new WildAppleTree();

        forestLocation.setGround(forestTree);
        plainsLocation.setGround(plainsTree);

        // Both should produce at same rate
        for (int i = 0; i < 3; i++) {
            forestLocation.tick();
            plainsLocation.tick();
        }

        assertEquals(countApplesAround(forestLocation),
                countApplesAround(plainsLocation),
                "Mature trees should behave identically on both maps");
    }

    // ========== Test 4: Yew Berry Sapling Growth ==========

    @Test
    @DisplayName("Test 4.1: Yew Berry Sapling - Normal 50% growth chance")
    void testYewBerrySaplingGrowthChance() throws Exception {
        // Test multiple times to verify probabilistic behavior
        int growthCount = 0;
        int trials = 100;

        for (int trial = 0; trial < trials; trial++) {
            YewBerrySapling sapling = new YewBerrySapling();
            Location testLoc = forestMap.at(1, 1);
            testLoc.setGround(sapling);

            // Tick 3 times (growth check interval)
            for (int i = 0; i < 3; i++) {
                testLoc.tick();
            }

            if (testLoc.getGround() instanceof YewBerryTree) {
                growthCount++;
            }
        }

        // Should be roughly 50% (allow 30-70% range for randomness)
        double growthRate = (double) growthCount / trials;
        assertTrue(growthRate >= 0.3 && growthRate <= 0.7,
                "Growth rate should be approximately 50% (was " + (growthRate * 100) + "%)");
    }

    @Test
    @DisplayName("Test 4.2: Yew Berry Sapling - Boundary production on Plains (every 2 turns)")
    void testYewBerrySaplingPlainsProduction() throws Exception {
        YewBerrySapling sapling = new YewBerrySapling();
        plainsLocation.setGround(sapling);

        // Turn 1: No production
        plainsLocation.tick();
        assertEquals(0, countYewBerriesAround(plainsLocation),
                "Should not produce on turn 1");

        // Turn 2: Should produce (boundary)
        plainsLocation.tick();
        assertEquals(1, countYewBerriesAround(plainsLocation),
                "Should produce on turn 2 on Plains");
    }

    @Test
    @DisplayName("Test 4.3: Yew Berry Sapling - Edge case no production on Forest")
    void testYewBerrySaplingForestNoProduction() throws Exception {
        YewBerrySapling sapling = new YewBerrySapling();
        forestLocation.setGround(sapling);

        // Tick multiple times - should never produce on Forest
        for (int i = 0; i < 4; i++) {
            forestLocation.tick();
            assertEquals(0, countYewBerriesAround(forestLocation),
                    "Sapling should never produce on Forest map");
        }
    }

    // ========== Test 5: Yew Berry Tree Production ==========

    @Test
    @DisplayName("Test 5.1: Yew Berry Tree - Normal production (every 5 turns)")
    void testYewBerryTreeNormalProduction() throws Exception {
        YewBerryTree tree = new YewBerryTree();
        forestLocation.setGround(tree);

        // Turn 1-4: No production
        for (int i = 1; i <= 4; i++) {
            forestLocation.tick();
            assertEquals(0, countYewBerriesAround(forestLocation),
                    "Should not produce before turn 5");
        }

        // Turn 5: Should produce
        forestLocation.tick();
        assertEquals(1, countYewBerriesAround(forestLocation),
                "Should produce on turn 5");
    }

    @Test
    @DisplayName("Test 5.2: Yew Berry Tree - Boundary case (exactly every 5 turns)")
    void testYewBerryTreeProductionBoundary() throws Exception {
        YewBerryTree tree = new YewBerryTree();
        plainsLocation.setGround(tree);

        int expectedBerries = 0;
        for (int turn = 1; turn <= 15; turn++) {
            plainsLocation.tick();
            if (turn % 5 == 0) {
                expectedBerries++;
                assertEquals(expectedBerries, countYewBerriesAround(plainsLocation),
                        "Should produce exactly at turn " + turn);
            }
        }
    }

    @Test
    @DisplayName("Test 5.3: Yew Berry Tree - Edge case (consistent on both maps)")
    void testYewBerryTreeConsistentBehavior() throws Exception {
        YewBerryTree forestTree = new YewBerryTree();
        YewBerryTree plainsTree = new YewBerryTree();

        forestLocation.setGround(forestTree);
        plainsLocation.setGround(plainsTree);

        // Both should produce at same rate
        for (int i = 0; i < 5; i++) {
            forestLocation.tick();
            plainsLocation.tick();
        }

        assertEquals(countYewBerriesAround(forestLocation),
                countYewBerriesAround(plainsLocation),
                "Mature yew trees should behave identically on both maps");
    }

    // ========== Helper Methods ==========

    private int countApplesAround(Location center) {
        int count = 0;
        // Check center and all adjacent locations
        for (var item : center.getItems()) {
            if (item instanceof Apple) count++;
        }
        for (var exit : center.getExits()) {
            for (var item : exit.getDestination().getItems()) {
                if (item instanceof Apple) count++;
            }
        }
        return count;
    }

    private int countYewBerriesAround(Location center) {
        int count = 0;
        // Check center and all adjacent locations
        for (var item : center.getItems()) {
            if (item instanceof YewBerry) count++;
        }
        for (var exit : center.getExits()) {
            for (var item : exit.getDestination().getItems()) {
                if (item instanceof YewBerry) count++;
            }
        }
        return count;
    }

    // Mock ground for testing
    private static class MockGround extends Ground {
        public MockGround() {
            super('.', "Mock Ground");
        }
    }
}