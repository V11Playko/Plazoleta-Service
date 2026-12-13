package com.plazoleta.traceabilityclient.config;

import com.plazoleta.traceabilityclient.ITraceabilityServiceClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class TraceabilityClientConfig {

    @Bean
    public ITraceabilityServiceClient traceabilityServiceClient(@Value("${services.traceability.url}") String baseUrl) {
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor(new BearerTokenInterceptor())
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(ITraceabilityServiceClient.class);
    }
}
