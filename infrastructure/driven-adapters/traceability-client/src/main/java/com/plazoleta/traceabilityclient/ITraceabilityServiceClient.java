package com.plazoleta.traceabilityclient;

import com.plazoleta.traceabilityclient.dto.OrderTimeClientResponse;
import com.plazoleta.traceabilityclient.dto.OrderTimesClientRequest;
import com.plazoleta.traceabilityclient.dto.TraceabilityClientRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

@HttpExchange("/api/v1/traceability")
public interface ITraceabilityServiceClient {

    @PostExchange("")
    void register(@RequestBody TraceabilityClientRequest request);

    @PostExchange("/orders/times")
    List<OrderTimeClientResponse> findOrderTimes(@RequestBody OrderTimesClientRequest request);
}
