package com.kortega90.templatecrudjava25.config.resttemplate;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.util.List;

@Configuration
@Profile("dev")
public class DevRestTemplateConfig extends BaseRestTemplateConfig {

    @Bean
    @Primary
    public RestTemplate restTemplate(HttpConnectionMetrics metrics) throws Exception {
        RestTemplate restTemplate = new RestTemplate(devRequestFactory(metrics));
        restTemplate.setInterceptors(List.of(new MetricsInterceptor(metrics)));
        return restTemplate;
    }

    @Bean
    public HttpComponentsClientHttpRequestFactory devRequestFactory(HttpConnectionMetrics metrics) throws Exception {
        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial((chain, authType) -> true)
                .build();
        PoolingHttpClientConnectionManager manager = createConnectionManager(metrics);
        CloseableHttpClient httpClient = createHttpClient(manager, sslContext);
        return new HttpComponentsClientHttpRequestFactory(httpClient);
    }
}
