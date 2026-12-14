package com.plazoleta.traceabilityclient.adapter;

import com.plazoleta.model.exception.TraceabilityServiceUnavailableException;
import com.plazoleta.model.traceability.OrderTime;
import com.plazoleta.model.traceability.OrderTrace;
import com.plazoleta.model.traceability.gateways.ITraceabilityPort;
import com.plazoleta.traceabilityclient.ITraceabilityServiceClient;
import com.plazoleta.traceabilityclient.dto.OrderTimesClientRequest;
import com.plazoleta.traceabilityclient.mapper.ITraceabilityClientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TraceabilityClientAdapter implements ITraceabilityPort {

    private final ITraceabilityServiceClient traceabilityServiceClient;
    private final ITraceabilityClientMapper traceabilityClientMapper;

    @Override
    public void register(OrderTrace orderTrace) {
        try {
            traceabilityServiceClient.register(traceabilityClientMapper.toRequest(orderTrace));
        } catch (RestClientException e) {
            throw new TraceabilityServiceUnavailableException();
        }
    }

    @Override
    public List<OrderTime> findOrderTimes(List<Long> idOrders) {
        try {
            return traceabilityServiceClient.findOrderTimes(new OrderTimesClientRequest(idOrders)).stream()
                    .map(traceabilityClientMapper::toOrderTime)
                    .toList();
        } catch (RestClientException e) {
            throw new TraceabilityServiceUnavailableException();
        }
    }
}
