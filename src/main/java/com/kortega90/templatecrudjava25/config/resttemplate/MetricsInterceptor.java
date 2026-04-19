package com.kortega90.templatecrudjava25.config.resttemplate;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

public class MetricsInterceptor implements ClientHttpRequestInterceptor {

    private final HttpConnectionMetrics metrics;

    public MetricsInterceptor(HttpConnectionMetrics metrics) {
        this.metrics = metrics;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {
        long start = System.currentTimeMillis();
        metrics.recordRequest();
        try {
            return execution.execute(request, body);
        } catch (IOException e) {
            metrics.recordError();
            throw e;
        } finally {
            metrics.recordResponseTime(System.currentTimeMillis() - start);
            metrics.recordCompletion();
        }
    }
}
