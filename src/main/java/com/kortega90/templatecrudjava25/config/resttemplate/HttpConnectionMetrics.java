package com.kortega90.templatecrudjava25.config.resttemplate;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

@Component
public class HttpConnectionMetrics {

    private final AtomicInteger activeRequests = new AtomicInteger();
    private final LongAdder totalRequests = new LongAdder();
    private final LongAdder failedRequests = new LongAdder();
    private final AtomicLong totalResponseTime = new AtomicLong();
    private final LongAdder totalCompletedRequests = new LongAdder();

    public void recordRequest() {
        activeRequests.incrementAndGet();
        totalRequests.increment();
    }

    public void recordCompletion() {
        activeRequests.decrementAndGet();
        totalCompletedRequests.increment();
    }

    public void recordError() {
        failedRequests.increment();
    }

    public void recordResponseTime(long milliseconds) {
        totalResponseTime.addAndGet(milliseconds);
    }

    public double getLoadFactor() {
        return Math.min(1.0, activeRequests.get() / 50.0);
    }

    public int getActiveRequests() {
        return activeRequests.get();
    }

    public long getTotalRequests() {
        return totalRequests.sum();
    }

    public long getFailedRequests() {
        return failedRequests.sum();
    }

    public double getAverageResponseTime() {
        long completed = totalCompletedRequests.sum();
        return completed > 0 ? (double) totalResponseTime.get() / completed : 0;
    }

    public double getErrorRate() {
        long total = totalRequests.sum();
        return total > 0 ? (double) failedRequests.sum() / total : 0;
    }
}
