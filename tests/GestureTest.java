package local.han.qingbo;

public final class GestureTest {
    private static boolean sequence(int interval, int... volumes) {
        Gesture g = new Gesture(Gesture.DEFAULT_MS);
        int hits = 0;
        for (int i = 1; i < volumes.length; i++) {
            if (g.change(3, volumes[i-1], volumes[i], i * interval, true)) hits++;
        }
        return hits != 0;
    }

    public static void main(String[] args) {
        assert sequence(160, 4,5,4);
        assert Gesture.DEFAULT_MS == 450;
        assert sequence(450, 38,39,38);
        assert !sequence(451, 4,5,4);
        for (int window = 100; window <= 1000; window += 10) {
            Gesture boundary = new Gesture(window);
            assert !boundary.change(3,4,5,1000,true);
            assert boundary.change(3,5,4,1000+window,true);
            assert !boundary.change(3,4,5,3000,true);
            assert !boundary.change(3,5,4,3001+window,true);
        }
        Gesture fast = new Gesture(100);
        assert !fast.change(3,4,5,0,true);
        assert !fast.change(3,5,6,200,true);
        assert !fast.change(3,6,5,260,true);
        assert !sequence(858, 4,5,4);
        assert !sequence(160, 5,4,5);
        assert !sequence(160, 4,5,6,5,4);
        assert !sequence(160, 4,5,6,7);
        assert !sequence(160, 0,1,0);
        assert !sequence(160, 4,6,4);
        assert !sequence(160, 4,0,4);
        Gesture g = new Gesture(Gesture.DEFAULT_MS);
        assert !g.change(9,4,5,1241,true);
        assert !g.change(3,4,5,1254,true);
        assert !g.change(10,4,5,1256,true);
        assert !g.change(9,5,4,1690,true);
        assert g.change(3,5,4,1698,true);
        assert !g.change(10,5,4,1700,true);
        assert !g.change(3,4,5,1800,true);
        assert !g.change(3,5,4,1900,true);
        assert !g.change(3,4,5,3000,true);
        assert g.change(3,5,4,3200,true);
        assert !g.change(3,4,5,4500,true);
        assert !g.change(3,5,4,4700,false);
        assert !g.change(3,4,5,6000,true);
        g.reset();
        assert !g.change(3,5,4,6200,true);
        System.out.println("Gesture tests passed");
    }
}
