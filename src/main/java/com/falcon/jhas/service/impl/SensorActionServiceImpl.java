package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.SensorAction;
import com.falcon.jhas.domain.enumeration.RequestType;
import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorActionFromClientDTO;
import com.falcon.jhas.repository.SensorActionRepo;
import com.falcon.jhas.service.SensorActionService;
import com.falcon.jhas.service.exception.ActionExecutionException;
import com.falcon.jhas.service.exception.InvalidDataException;
import com.falcon.jhas.service.factory.SensorActionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SensorActionServiceImpl implements SensorActionService {

    private final Logger log = LoggerFactory.getLogger(SensorActionServiceImpl.class);

    private final SensorActionRepo sensorActionRepo;

    public SensorActionServiceImpl(SensorActionRepo sensorActionRepo) {
        this.sensorActionRepo = sensorActionRepo;
    }

    @Override
    public Mono<SensorActionForReturnDTO> save(SensorActionFromClientDTO dto) {
        log.debug("save sensor action: {}", dto);
        if (Objects.equals(dto.id(), "")) {
            throw new InvalidDataException("The Action id is invalid", "Empty string");
        }
        return sensorActionRepo.save(SensorActionFactory.from(dto))
                .map(SensorActionForReturnDTO::from);
    }

    @Override
    public Mono<Void> delete(String id) {
        log.debug("delete sensor action: {}", id);
        return sensorActionRepo.deleteById(id);
    }

    @Override
    public Flux<SensorActionForReturnDTO> getSensorActions(String sensorName) {
        log.debug("get sensor actions: {}", sensorName);
        return sensorActionRepo.findSensorActionBySensorName(sensorName)
                .map(SensorActionForReturnDTO::from);
    }

    @Override
    public Mono<SensorActionForReturnDTO> getById(String actionId) {
        log.debug("get sensor action: {}", actionId);
        return sensorActionRepo.findById(actionId)
                .map(SensorActionForReturnDTO::from);
    }

    @Override
    public Mono<Map<String, Object>> executeRequest(String actionId) {
        log.debug("execute sensor action: {}", actionId);
        return sensorActionRepo.findById(actionId)
                .flatMap(sensorAction -> buildRequest(sensorAction)
                        .retrieve()
                        .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {}))
                .onErrorResume(exception -> {
                    String exMessage = exception.getMessage();
                    return Mono.error( new ActionExecutionException("Error while action execution", exMessage));
                });
    }

    @Override
    public Mono<Map<String, List<SensorActionForReturnDTO>>> getActionsForSensors(List<String> sensorNames) {
        log.debug("Het sensor actions for the list of sensors: {}", sensorNames);
        return sensorActionRepo.findBySensorNameIn(sensorNames)
                .log()
                .map(SensorActionForReturnDTO::from)
                .collectMultimap(SensorActionForReturnDTO::sensorName)
                .log()
                .map(map -> Collections.unmodifiableMap(
                        map.entrySet().stream().collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> List.copyOf(entry.getValue())
                        ))
                ));
    }

    private Function<WebClient, WebClient.RequestHeadersUriSpec<?>> requestForType(RequestType requestType) {
        return switch (requestType) {
            case GET -> WebClient::get;
            case POST -> WebClient::post;
            case PUT -> WebClient::put;
            case DELETE -> WebClient::delete;
        };
    }


    private WebClient.RequestHeadersUriSpec<?> buildRequest(SensorAction action) {
        return requestForType(action.getRequestType())
                .apply(getWebClient(action));
    }

    private WebClient getWebClient(SensorAction action) {
        WebClient.Builder builder = WebClient.builder().baseUrl(action.getQuery());
        if (action.getHeaders() != null && !action.getHeaders().isEmpty()) {
            builder.defaultHeaders(httpHeaders -> action.getHeaders().stream()
                    .filter(h -> h.getName() != null && h.getValues() != null)
                    .forEach(h -> h.getValues().forEach(v -> httpHeaders.add(h.getName(), v)))
            );
        }
        return builder.build();
    }

}
