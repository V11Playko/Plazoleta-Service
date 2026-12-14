package com.plazoleta.model.traceability.gateways;

import com.plazoleta.model.traceability.OrderTime;
import com.plazoleta.model.traceability.OrderTrace;

import java.util.List;

public interface ITraceabilityPort {

    void register(OrderTrace orderTrace);

    List<OrderTime> findOrderTimes(List<Long> idOrders);
}
