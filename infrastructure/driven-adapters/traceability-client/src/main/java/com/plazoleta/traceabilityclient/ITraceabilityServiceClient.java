package com.plazoleta.traceabilityclient;

import com.plazoleta.traceabilityclient.dto.TraceabilityClientRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/api/v1/traceability")
public interface ITraceabilityServiceClient {

    @PostExchange("")
    void register(@RequestBody TraceabilityClientRequest request);
}
