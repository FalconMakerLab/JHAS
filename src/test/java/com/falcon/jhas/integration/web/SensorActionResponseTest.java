package com.falcon.jhas.integration.web;

import com.falcon.jhas.domain.SensorAction;
import com.falcon.jhas.domain.enumeration.RequestType;
import com.falcon.jhas.repository.SensorActionRepo;
import com.falcon.jhas.service.impl.SensorActionServiceImpl;
import com.falcon.jhas.web.handler.SensorActionHandler;
import com.falcon.jhas.web.router.SensorActionRouter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@WireMockTest
class SensorActionResponseTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"temperature\":22.5,\"humidity\":61}",
            "{\"SWITCH_ONE\":\"ENABLED\",\"SWITCH_TWO\":\"DISABLED\"}",
            "[{\"name\":\"temperature\",\"value\":0},{\"nested\":[false,null]}]",
            "[1,2,3]", "[]", "{}", "0", "false", "\"ENABLED\"", "null"
    })
    void returnsSensorJsonWithoutSavingReadings(String json, WireMockRuntimeInfo server) throws Exception {
        stubFor(get("/readings").willReturn(okJson(json)));
        SensorActionRepo repo = mock(SensorActionRepo.class);
        SensorAction action = SensorAction.builder().sensorName("pico").action("Read")
                .requestType(RequestType.GET).query(server.getHttpBaseUrl() + "/readings").build();
        when(repo.findById("action")).thenReturn(Mono.just(action));
        var handler = new SensorActionHandler(new SensorActionServiceImpl(repo));
        var client = WebTestClient.bindToRouterFunction(new SensorActionRouter().sensorActionRoutes(handler)).build();

        byte[] body = client.put().uri("/api/sensor-action/execute/action")
                .exchange().expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody().returnResult().getResponseBody();

        ObjectMapper mapper = new ObjectMapper();
        assertThat(body).isNotEmpty();
        assertThat(mapper.readTree(body)).isEqualTo(mapper.readTree(json));
        org.mockito.Mockito.verify(repo).findById("action");
        verifyNoMoreInteractions(repo);
    }
}
