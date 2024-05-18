package com.falcon.jhas.web.router;

import com.falcon.jhas.web.handler.SensorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class SensorRouter {

    @Bean
    public RouterFunction<ServerResponse> sensorDataBucketRoutes(SensorHandler sensorHandler) {
        return RouterFunctions.route()
                .GET("/api/sensors", sensorHandler::getSensorsPage)
                .build();
    }

}
