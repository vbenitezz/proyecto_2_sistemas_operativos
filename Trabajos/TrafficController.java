import java.util.concurrent.Semaphore;
import java.util.Map;
import java.util.HashMap;

public class TrafficController {
    private final Map<String, Semaphore> semaphores = new HashMap<>();

    public TrafficController() {

        semaphores.put("blue1", new Semaphore(4, true));
        semaphores.put("blue2", new Semaphore(4, true));
        semaphores.put("blue3", new Semaphore(4, true));

        semaphores.put("green1", new Semaphore(6, true));
        semaphores.put("green2", new Semaphore(4, true));
        semaphores.put("green3", new Semaphore(4, true));
        semaphores.put("green4", new Semaphore(4, true));

        semaphores.put("stretch1", new Semaphore(1));
        semaphores.put("stretch2", new Semaphore(1));
        semaphores.put("stretch3", new Semaphore(1));
    }

    public boolean tryAcquire(String key) {
        Semaphore s = semaphores.get(key);
        return s.tryAcquire();
    }

    public void acquire(String key) throws InterruptedException {
        semaphores.get(key).acquire();
    }

    public void release(String key) {
        semaphores.get(key).release();
    }

    public int availablePermits(String key) {
        return semaphores.get(key).availablePermits();
    }
}