import com.flavor_immersed_daily_mari.Shoreline;
import static com.flavor_immersed_daily_mari.Shoreline.Kind.*;

public class ShorelineTest {
    public static void main(String[] args) {
        for (int threshold : new int[]{80,95,65,55,15,75}) {
            int hits=0;
            for(int x=-512;x<512;x++) for(int z=-512;z<512;z++)
                if (Shoreline.patch(82741L,x,z)<threshold) hits++;
            double percent=hits*100.0/1048576;
            assert Math.abs(percent-threshold)<1;
            System.out.printf("%d %.3f%n",threshold,percent);
        }
        for (int origin = -20; origin <= 20; origin++) {
            int coast = origin;
            Shoreline.Grid straight = (x, z) -> x == coast ? COAST : x > coast ? OCEAN : OTHER;
            int width = 0;
            for (int x = coast * 4; x < coast * 4 + 32; x++) {
                if (Shoreline.find(straight, x >> 2, 0) != null) width++;
            }
            assert width == 8;
        }
        for (int size = 1; size <= 8; size++) {
            int end = size + 1;
            Shoreline.Grid strait = (x, z) -> x <= 0 || x >= end ? COAST : OCEAN;
            boolean open = false;
            for (int x = 1; x < end; x++) open |= Shoreline.find(strait, x, 0) == null;
            assert open;
        }
        Shoreline.Grid island = (x, z) -> x == 0 && z == 0 ? COAST : OCEAN;
        assert Shoreline.find(island, 0, 0) == null;
        assert Shoreline.find(island, 1, 1) != null;
        assert Shoreline.find(island, 3, 0) == null;
        assert Shoreline.find((x, z) -> x == 0 ? COAST : OTHER, 1, 0) == null;
        int changed = 0;
        for (int x = -128; x <= 128; x++) {
            int floor = Shoreline.floor(42, x, -17, 63);
            assert floor == 61 || floor == 62;
            assert floor == Shoreline.floor(42, (x >> 4) * 16 + (x & 15), -17, 63);
            if (floor != Shoreline.floor(43, x, -17, 63)) changed++;
        }
        assert changed > 0;
        System.out.println("PASS: straight coasts, straits, island, inland water, seeds and chunk coordinates");
    }
}
