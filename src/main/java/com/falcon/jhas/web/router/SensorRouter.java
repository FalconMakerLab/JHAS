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
    public RouterFunction<ServerResponse> sensorRoutes(SensorHandler sensorHandler) {
        return RouterFunctions.route()
                .POST("/api/sensors", sensorHandler::createSensor)
                .PUT("/api/sensors", sensorHandler::updateSensor)
                .GET("/api/sensors", sensorHandler::getSensorsPage)
                .GET("/api/sensors/{sensorName}", sensorHandler::getSensorById)
                .DELETE("/api/sensors/{sensorName}", sensorHandler::deleteSensor)
                .build();
    }

}
