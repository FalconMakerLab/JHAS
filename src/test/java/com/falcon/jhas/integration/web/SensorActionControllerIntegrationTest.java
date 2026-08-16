package com.falcon.jhas.integration.web;

import com.falcon.jhas.domain.ActionHeader;
import com.falcon.jhas.domain.SensorAction;
import com.falcon.jhas.domain.enumeration.RequestType;
import com.falcon.jhas.dto.SensorActionForReturnDTO;
import com.falcon.jhas.dto.SensorActionFromClientDTO;
import com.falcon.jhas.integration.AbstractMongoContainerTest;
import com.falcon.jhas.repository.SensorActionRepo;
import com.falcon.jhas.web.handler.ErrorResponse;
import com.github.dockerjava.zerodep.shaded.org.apache.hc.core5.http.ContentType;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@WireMockTest
public class SensorActionControllerIntegrationTest extends AbstractMongoContainerTest {

    @Autowired
    private SensorActionRepo sensorActionRepository;

    @Autowired
    private WebTestClient webTestClient;

    @BeforeEach
    public void beforeEach() {
        sensorActionRepository.deleteAll().block();
    }

    public static SensorAction createSensorAction(String sensorName, SensorActionRepo repo) {
        SensorAction sensorAction = SensorAction.builder()
                .sensorName(sensorName).requestType(RequestType.GET)
                .action("Enable lights").query("http://localhost:8080/enable-lights/")
                .headers(List.of(
                        ActionHeader.create("Content-Type", List.of(ContentType.APPLICATION_JSON.toString()))
                ))
                .build();

        return repo.save(sensorAction).block();
    }

    @Test
    void shouldCreateSensorAction() {
        SensorActionFromClientDTO request = new SensorActionFromClientDTO(
                "sensor-1-action", "sensor-1", "Turn On", "http://192.168.0.12:80/switch-one/on",
                List.of(ActionHeader.create("Authorization", List.of("Bearer token"))),
                RequestType.GET
        );

        webTestClient.post()
                .uri("/api/sensor-action")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SensorActionForReturnDTO.class)
                .value(response -> {
                    assertThat(response.id()).isNotNull();
                    assertThat(response.sensorName()).isEqualTo("sensor-1");
                    assertThat(response.action()).isEqualTo("Turn On");
                    assertThat(response.query()).isEqualTo("http://192.168.0.12:80/switch-one/on");
                    assertThat(response.requestType()).isEqualTo(RequestType.GET);
                    assertThat(response.headers())
                            .hasSize(1)
                            .first()
                            .satisfies(header -> {
                                assertThat(header.getName()).isEqualTo("Authorization");
                                assertThat(header.getValues()).contains("Bearer token");
                            });
                });
    }

    @Test
    void shouldThrowWhenSensorActionIdIsEmptyString() {
        SensorActionFromClientDTO request = new SensorActionFromClientDTO(
                "", "sensor-1", "Turn On", "http://192.168.0.12:80/switch-one/on",
                List.of(ActionHeader.create("Authorization", List.of("Bearer token"))),
                RequestType.GET
        );

        webTestClient.post()
                .uri("/api/sensor-action")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ErrorResponse.class)
                .value(response -> {
                    assertThat(response.status()).isEqualTo(400);
                    assertThat(response.message()).isEqualTo("The Action id is invalid");
                    assertThat(response.body()).isEqualTo("Empty string");
                });
    }

    @Test
    void shouldGetSensorActionsBySensorName() {
        SensorAction sensorAction = new SensorAction.Builder()
                .id("sensor-1-action")
                .sensorName("sensor-1")
                .action("Turn On")
                .query("http://192.168.0.12:80/switch-one/on")
                .requestType(RequestType.GET)
                .headers(List.of(ActionHeader.create("Authorization", List.of("Bearer token"))))
                .build();

        sensorActionRepository.save(sensorAction).block();

        webTestClient.get()
                .uri("/api/sensor-action/sensor-1")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(SensorActionForReturnDTO.class)
                .value(actions -> {
                    assertThat(actions).isNotEmpty();
                    SensorActionForReturnDTO action = actions.get(0);
                    assertThat(action.id()).isEqualTo("sensor-1-action");
                    assertThat(action.sensorName()).isEqualTo("sensor-1");
                    assertThat(action.action()).isEqualTo("Turn On");
                    assertThat(action.query()).isEqualTo("http://192.168.0.12:80/switch-one/on");
                    assertThat(action.requestType()).isEqualTo(RequestType.GET);
                    assertThat(action.headers())
                            .hasSize(1)
                            .first()
                            .satisfies(header -> {
                                assertThat(header.getName()).isEqualTo("Authorization");
                                assertThat(header.getValues()).contains("Bearer token");
                            });
                });
    }

    @Test
    void shouldUpdateSensorAction() {
        SensorAction sensorAction = new SensorAction.Builder()
                .id("sensor-1-action")
                .sensorName("sensor-1")
                .action("Turn On")
                .query("http://192.168.0.12:80/switch-one/on")
                .requestType(RequestType.GET)
                .headers(List.of(ActionHeader.create("Authorization", List.of("Bearer token"))))
                .build();

        sensorActionRepository.save(sensorAction).block();

        SensorActionFromClientDTO updatedRequest = new SensorActionFromClientDTO(
                "sensor-1-action", "sensor-1", "Turn Off", "http://192.168.0.12:80/switch-one/off",
                List.of(ActionHeader.create("Authorization", List.of("Bearer token"))),
                RequestType.POST
        );

        webTestClient.put()
                .uri("/api/sensor-action")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updatedRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(SensorActionForReturnDTO.class)
                .value(response -> {
                    assertThat(response.id()).isEqualTo("sensor-1-action");
                    assertThat(response.sensorName()).isEqualTo("sensor-1");
                    assertThat(response.action()).isEqualTo("Turn Off");
                    assertThat(response.query()).isEqualTo("http://192.168.0.12:80/switch-one/off");
                    assertThat(response.requestType()).isEqualTo(RequestType.POST);
                    assertThat(response.headers())
                            .hasSize(1)
                            .first()
                            .satisfies(header -> {
                                assertThat(header.getName()).isEqualTo("Authorization");
                                assertThat(header.getValues()).contains("Bearer token");
                            });
                });
    }

    @Test
    void shouldDeleteSensorAction() {
        SensorAction sensorAction = new SensorAction.Builder()
                .id("sensor-1-action")
                .sensorName("sensor-1")
                .action("Turn On")
                .query("http://192.168.0.12:80/switch-one/on")
                .requestType(RequestType.GET)
                .headers(List.of(ActionHeader.create("Authorization", List.of("Bearer token"))))
                .build();

        sensorActionRepository.save(sensorAction).block();

        webTestClient.delete()
                .uri("/api/sensor-action/" + sensorAction.getId())
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/api/sensor-action/sensor-1")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(SensorActionForReturnDTO.class)
                .value(actions -> assertThat(actions).isEmpty());
    }

    @Test
    void shouldAllowCorsPreflightForSensorActionDelete() {
        webTestClient.options()
                .uri("/api/sensor-action/67df03bc00016839ff127c95")
                .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "DELETE")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200");
    }

    @Test
    void shouldExecuteSensorAction_withSuccessAction(WireMockRuntimeInfo wireMockRuntimeInfo) {
        String baseUrl = wireMockRuntimeInfo.getHttpBaseUrl();

        WireMock.stubFor(get(urlPathEqualTo("/switch-one/on"))
                .withHeader(AUTHORIZATION, equalTo("Bearer token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\": \"success\"}")));


        SensorAction sensorAction = new SensorAction.Builder()
                .sensorName("sensor-1-action")
                .action("Turn On")
                .query(baseUrl + "/switch-one/on")
                .requestType(RequestType.GET)
                .headers(List.of(ActionHeader.create("Authorization", List.of("Bearer token"))))
                .build();

        SensorAction savedAction = sensorActionRepository.save(sensorAction).block();
        assertThat(savedAction).isNotNull();

        record responseObject(String status) { }

        webTestClient.put()
                .uri("/api/sensor-action/execute/" + savedAction.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(responseObject.class)
                .value(response -> assertThat(response.status()).isEqualTo("success"));
    }

    @Test
    @Disabled
    void shouldHandleWireMockErrorResponses(WireMockRuntimeInfo wireMockRuntimeInfo) {
        String baseUrl = wireMockRuntimeInfo.getHttpBaseUrl();

        WireMock.stubFor(get(urlPathEqualTo("/switch-one/on"))
                .withHeader(AUTHORIZATION, equalTo("Bearer token"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Bad Request\"}")));

        SensorAction sensorActionWithBadRequest = new SensorAction.Builder()
                .sensorName("sensor-1-action")
                .action("Turn On")
                .query(baseUrl + "/switch-one/on")
                .requestType(RequestType.GET)
                .headers(List.of(ActionHeader.create("Authorization", List.of("Bearer token"))))
                .build();

        SensorAction savedBadRequestAction = sensorActionRepository.save(sensorActionWithBadRequest).block();
        assertThat(savedBadRequestAction).isNotNull();

        webTestClient.put()
                .uri("/api/sensor-action/execute/" + savedBadRequestAction.getId())
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void shouldHandleWireMockConnectionErrors() {
        // Use a non-existent host to simulate connection failure
        String unreachableUrl = "http://localhost:9999/switch-one/on";

        SensorAction sensorActionWithConnectionError = new SensorAction.Builder()
                .sensorName("sensor-1-action")
                .action("Turn On")
                .query(unreachableUrl)
                .requestType(RequestType.GET)
                .headers(List.of(ActionHeader.create("Authorization", List.of("Bearer token"))))
                .build();

        SensorAction savedConnectionErrorAction = sensorActionRepository.save(sensorActionWithConnectionError).block();
        assertThat(savedConnectionErrorAction).isNotNull();

        webTestClient.put()
                .uri("/api/sensor-action/execute/" + savedConnectionErrorAction.getId())
                .exchange()
                .expectStatus().is5xxServerError();
    }

}
