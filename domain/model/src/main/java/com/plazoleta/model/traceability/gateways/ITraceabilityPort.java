package com.plazoleta.model.traceability.gateways;

import com.plazoleta.model.traceability.OrderTrace;

public interface ITraceabilityPort {

    void register(OrderTrace orderTrace);
}
