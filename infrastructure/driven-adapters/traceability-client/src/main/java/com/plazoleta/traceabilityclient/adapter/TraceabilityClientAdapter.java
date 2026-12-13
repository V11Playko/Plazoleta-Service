package com.plazoleta.traceabilityclient.adapter;

import com.plazoleta.model.exception.TraceabilityServiceUnavailableException;
import com.plazoleta.model.traceability.OrderTrace;
import com.plazoleta.model.traceability.gateways.ITraceabilityPort;
import com.plazoleta.traceabilityclient.ITraceabilityServiceClient;
import com.plazoleta.traceabilityclient.dto.TraceabilityClientRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class TraceabilityClientAdapter implements ITraceabilityPort {

    private final ITraceabilityServiceClient traceabilityServiceClient;

    @Override
    public void register(OrderTrace orderTrace) {
        try {
            traceabilityServiceClient.register(new TraceabilityClientRequest(
                    orderTrace.getIdOrder(),
                    orderTrace.getIdClient(),
                    orderTrace.getClientEmail(),
                    orderTrace.getPreviousState(),
                    orderTrace.getNewState(),
                    orderTrace.getIdEmployee(),
                    orderTrace.getEmployeeEmail()));
        } catch (RestClientException e) {
            throw new TraceabilityServiceUnavailableException();
        }
    }
}
