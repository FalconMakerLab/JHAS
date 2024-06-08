package com.falcon.jhas.web.handler;

import com.falcon.jhas.service.SensorService;
import com.falcon.jhas.web.util.PaginationUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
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
}
