public class FixedWindowRateLimiter {
    private final long windowSize;
    private final long maxRequests;
    private long windowStartTime;
    private long counter;

    public FixedWindowRateLimiter(long windowSize, long maxRequests){
        this.maxRequests = maxRequests;
        this.windowSize = windowSize;
        this.windowStartTime = System.currentTimeMillis();
        this.counter = 0;
    }

    public synchronized void scheduleWindow() throws InterruptedException {
        Thread.sleep(2000);
        windowStartTime = System.currentTimeMillis();
        counter = 0;
    }

    public synchronized boolean requestAllowed(){
        long timeElapsed = System.currentTimeMillis() - windowStartTime;
        if(counter < maxRequests && timeElapsed < windowSize){
            counter++;
            return true;
        }
        return false;
    }

    public static void main(String[] args) throws InterruptedException {
        FixedWindowRateLimiter limiter = new FixedWindowRateLimiter(6, 10);
        for(int i=0;i<20;i++){
            if(limiter.requestAllowed()){
                System.out.println("Requests processed: " + limiter.counter
                        + " at timestamp: " + System.currentTimeMillis());
            }
            else{
                System.out.println("Requests not processed "
                        + " at timestamp: " + System.currentTimeMillis());
            }
            if(i==10){
                limiter.scheduleWindow();
            }
            Thread.sleep(2);
        }
    }
}
