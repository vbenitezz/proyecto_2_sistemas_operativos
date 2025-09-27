import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class PositionLock {
    private static final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    public static void acquire(int street, int avenue) {
        String key = street + "," + avenue;
        locks.computeIfAbsent(key, k -> new ReentrantLock()).lock();
    }

    public static void release(int street, int avenue) {
        String key = street + "," + avenue;
        ReentrantLock lock = locks.get(key);
        if(lock != null) {
            lock.unlock();
        }
    }
    
}
