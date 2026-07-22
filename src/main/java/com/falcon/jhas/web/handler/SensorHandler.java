package com.falcon.jhas.web.handler;

import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import com.falcon.jhas.service.SensorService;
import com.falcon.jhas.web.util.PaginationUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class SensorHandler {

    private final SensorService sensorService;

    public SensorHandler(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    public Mono<ServerResponse> getSensorsPage(ServerRequest serverRequest) {
        return sensorService.getAll(PaginationUtil.getPage(serverRequest)).flatMap(page -> {
            HttpHeaders headers = PaginationUtil.createPaginationHeaders(page);
            return ServerResponse.ok().headers(httpHeaders -> httpHeaders.addAll(headers))
                    .bodyValue(page.getContent());
        });
    }

    public Mono<ServerResponse> createSensor(ServerRequest serverRequest) {
        return executeSaveOperation(serverRequest);
    }

    public Mono<ServerResponse> updateSensor(ServerRequest serverRequest) {
        return executeSaveOperation(serverRequest);
    }

    public Mono<ServerResponse> getSensorById(ServerRequest serverRequest) {
        String sensorName = serverRequest.pathVariable("sensorName");
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(sensorService.getById(sensorName), SensorForReturnDTO.class);
    }

    public Mono<ServerResponse> deleteSensor(ServerRequest serverRequest) {
        String sensorName = serverRequest.pathVariable("sensorName");
        SensorForSaveDTO dto = new SensorForSaveDTO(sensorName, null, null, null);
        return sensorService.delete(dto)
                .then(ServerResponse.noContent().build());
    }

    private Mono<ServerResponse> executeSaveOperation(ServerRequest serverRequest) {
        return serverRequest.body(BodyExtractors.toMono(SensorForSaveDTO.class))
                .log().flatMap(dto -> {
                    Mono<SensorForReturnDTO> responseMono;
                    HttpStatus httpStatus =
                            serverRequest.method() == HttpMethod.POST ? HttpStatus.CREATED : HttpStatus.OK;
                    if (dto.sensorActions() != null && !dto.sensorActions().isEmpty()) {
                        responseMono = sensorService.saveWithActions(dto);
                    } else {
                        responseMono = sensorService.save(dto);
                    }
                    return ServerResponse
                            .status(httpStatus)
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(responseMono, SensorForReturnDTO.class);
                });
    }

}
