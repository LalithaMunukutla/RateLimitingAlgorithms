public class TokenBucketRateLimiter {
    private final long capacity;
    private final long refillRate;
    private long tokens;
    private long lastRefillTime;

    public TokenBucketRateLimiter(int capacity, int refillRate){
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.tokens = capacity;
        this.lastRefillTime = System.currentTimeMillis();
    }

    public synchronized void refillTokens(){
        long timeElapsed = System.currentTimeMillis() - this.lastRefillTime;
        if(timeElapsed > 0){
            tokens = Math.min(this.capacity, this.tokens+this.refillRate*timeElapsed);
            this.lastRefillTime = System.currentTimeMillis();
        }
    }

    public synchronized boolean consumeToken(){
        refillTokens();
        if(this.tokens > 0){
            tokens--;
            return true;
        }
        return false;
    }

    public static void main(String[] args) throws InterruptedException {
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5,1);
        for(int i=0;i<10;i++){
            if(limiter.consumeToken()){
                System.out.println("Request " + (i+1) +  " processed and token left = "+ limiter.tokens);
            }
            else{
                System.out.println("Request " + (i+1) + " is not processed and token left = "+ limiter.tokens);
            }
            Thread.sleep(10);
        }
    }
}
