public class LeakyBucketRateLimiter {
    public long waterLevel;
    public final long bucketSize;
    public final long leakRate;
    public long lastUpdated;

    public LeakyBucketRateLimiter(long bucketSize, long leakRate){
        this.waterLevel = bucketSize -1;
        this.bucketSize = bucketSize;
        this.leakRate = leakRate;
        this.lastUpdated = System.currentTimeMillis();
    }

    public synchronized boolean addDataToBucket(long dataSize){
        if(waterLevel + dataSize <= bucketSize){
            waterLevel += dataSize;
            return true;
        }
        waterLevel = bucketSize;
        return false;
    }

    public synchronized void leak(){
        long timeElapsed = System.currentTimeMillis() - lastUpdated;
        long leakedData = timeElapsed * leakRate;
        if(leakedData > 0){
            waterLevel = Math.max(0, waterLevel - leakRate);
            lastUpdated = System.currentTimeMillis();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        LeakyBucketRateLimiter limiter = new LeakyBucketRateLimiter(20, 2);
        for(int i=0;i<20;i++){
            limiter.leak();
            if(i == 10){
                if(limiter.addDataToBucket(25)){
                    System.out.println("current bucket size: " + (limiter.bucketSize) +
                            "; current water level: " + (limiter.waterLevel));
                }
            }
            System.out.println("current bucket size: " + (limiter.bucketSize) +
                    "; current water level: " + (limiter.waterLevel) + " after " + (i+1) + " request");
            Thread.sleep(5);
        }
    }
}
