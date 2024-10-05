package com.falcon.jhas.web.handler;

import com.falcon.jhas.dto.SensorForReturnDTO;
import com.falcon.jhas.dto.SensorForSaveDTO;
import com.falcon.jhas.service.SensorService;
import com.falcon.jhas.web.util.PaginationUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;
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
        Mono<SensorForSaveDTO> sensorForSave = serverRequest.body(BodyExtractors.toMono(SensorForSaveDTO.class));
        return sensorForSave.log().flatMap(dto ->
                    ServerResponse
                            .status(HttpStatus.CREATED)
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(sensorService.save(dto), SensorForReturnDTO.class)
                );
    }

    public Mono<ServerResponse> updateSensor(ServerRequest serverRequest) {
        Mono<SensorForSaveDTO> sensorForSave = serverRequest.body(BodyExtractors.toMono(SensorForSaveDTO.class));
        return sensorForSave.log().flatMap(dto ->
                ServerResponse.status(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(sensorService.save(dto), SensorForReturnDTO.class)
        );
    }

}
