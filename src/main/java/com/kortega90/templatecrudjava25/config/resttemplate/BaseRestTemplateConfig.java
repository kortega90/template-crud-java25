package com.kortega90.templatecrudjava25.config.resttemplate;

import jakarta.annotation.PreDestroy;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.util.Timeout;

import javax.net.ssl.SSLContext;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public abstract class BaseRestTemplateConfig {

    private final List<ScheduledExecutorService> schedulers = new ArrayList<>();

    protected PoolingHttpClientConnectionManager createConnectionManager(HttpConnectionMetrics metrics) {
        PoolingHttpClientConnectionManager manager = new PoolingHttpClientConnectionManager();
        manager.setMaxTotal(100);
        manager.setDefaultMaxPerRoute(20);
        manager.setDefaultSocketConfig(SocketConfig.custom()
                .setSoTimeout(Timeout.ofSeconds(30))
                .build());

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        schedulers.add(scheduler);
        scheduler.scheduleAtFixedRate(() -> {
            int desiredSize = 5 + (int) (15 * metrics.getLoadFactor());
            manager.setDefaultMaxPerRoute(desiredSize);
        }, 1, 1, TimeUnit.MINUTES);

        return manager;
    }

    protected RequestConfig getRequestConfig() {
        return RequestConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(15))
                .setConnectionRequestTimeout(Timeout.ofSeconds(15))
                .setResponseTimeout(Timeout.ofSeconds(60))
                .build();
    }

    protected CloseableHttpClient createHttpClient(PoolingHttpClientConnectionManager manager,
                                                   SSLContext sslContext) {
        return HttpClientBuilder.create()
                .setConnectionManager(manager)
                .setDefaultRequestConfig(getRequestConfig())
                .build();
    }

    @PreDestroy
    public void destroy() {
        schedulers.forEach(executor -> {
            executor.shutdownNow();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.err.println("RestTemplate scheduler did not terminate in time.");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
