package com.falcon.jhas.web.router;

import com.falcon.jhas.web.handler.SensorDataBucketHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

@Configuration
public class SensorDataBucketRouter {

    @Bean
    public RouterFunction<ServerResponse> sensorDataBucketRoutes(SensorDataBucketHandler sensorDataBucketHandler) {
        return RouterFunctions
                .route(POST("/api/sensor-data-bucket"), sensorDataBucketHandler::addData);
    }
}
