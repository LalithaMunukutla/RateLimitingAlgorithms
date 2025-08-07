import java.util.LinkedList;
import java.util.Queue;

public class SlidingWindowRateLimiter {
    private final long windowSize;
    private final long maxRequests;
    private Queue<Long> timestampLogs;

    public SlidingWindowRateLimiter(long windowSize, long maxRequests){
        this.maxRequests = maxRequests;
        this.windowSize = windowSize;
        this.timestampLogs = new LinkedList<>();
    }

    public synchronized boolean allowRequest(){
        long currentTime = System.currentTimeMillis();
        while(!timestampLogs.isEmpty() && ((currentTime - timestampLogs.peek()) > windowSize)){
            timestampLogs.poll();
        }
        if(timestampLogs.size() < maxRequests){
            timestampLogs.offer(currentTime);
            return true;
        }
        return false;
    }

    public static void main(String[] args) throws InterruptedException {
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(5, 3);
        for(int i=0;i<10;i++){
            if(limiter.allowRequest()){
                System.out.println("Request " + (i+1)
                        + " can be processed of timestamp: " + limiter.timestampLogs.peek());
            }
            else{
                System.out.println("Request " + (i+1)
                        + " cannot be processed of timestamp: " + limiter.timestampLogs.peek());
            }
            Thread.sleep(1);
        }
    }
}
