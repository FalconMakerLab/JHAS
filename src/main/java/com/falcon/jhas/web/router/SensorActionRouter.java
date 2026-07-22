package com.falcon.jhas.web.router;

import com.falcon.jhas.web.handler.SensorActionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class SensorActionRouter {

    @Bean
    public RouterFunction<ServerResponse> sensorActionRoutes(SensorActionHandler sensorActionHandler) {
        return RouterFunctions.route()
                .GET("/api/sensor-action/{sensorName}", sensorActionHandler::getSensorActions)
                .POST("/api/sensor-action", sensorActionHandler::createSensorAction)
                .PUT("/api/sensor-action", sensorActionHandler::updateSensorAction)
                .DELETE("/api/sensor-action/{actionId}", sensorActionHandler::deleteSensorAction)
                .PUT("/api/sensor-action/execute/{actionId}", sensorActionHandler::executeSensorAction)
                .build();
    }
}
