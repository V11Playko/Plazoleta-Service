package com.plazoleta.traceabilityclient.mapper;

import com.plazoleta.model.traceability.OrderTime;
import com.plazoleta.model.traceability.OrderTrace;
import com.plazoleta.traceabilityclient.dto.OrderTimeClientResponse;
import com.plazoleta.traceabilityclient.dto.TraceabilityClientRequest;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityClientMapper {

    TraceabilityClientRequest toRequest(OrderTrace orderTrace);

    OrderTime toOrderTime(OrderTimeClientResponse orderTimeClientResponse);
}
