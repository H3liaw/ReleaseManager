package com.releasemanager;

import com.releasemanager.dto.DeployRequest;
import com.releasemanager.dto.DeployResponse;
import com.releasemanager.dto.ServiceVersionDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReleaseManagerIntegrationTest {

    @Autowired
    TestRestTemplate rest;

    @Test
    void specExample_fullSequence() {
        assertThat(deploy("Service A", 1)).isEqualTo(1);
        assertThat(deploy("Service B", 1)).isEqualTo(2);
        assertThat(deploy("Service A", 2)).isEqualTo(3);
        assertThat(deploy("Service B", 1)).isEqualTo(3);

        assertThat(getServices(2)).containsExactlyInAnyOrder(
                new ServiceVersionDto("Service A", 1),
                new ServiceVersionDto("Service B", 1));

        assertThat(getServices(3)).containsExactlyInAnyOrder(
                new ServiceVersionDto("Service A", 2),
                new ServiceVersionDto("Service B", 1));
    }

    @Test
    void deploy_sameVersionTwice_doesNotBumpSystemVersion() {
        assertThat(deploy("Service A", 1)).isEqualTo(1);
        assertThat(deploy("Service A", 1)).isEqualTo(1);
    }

    @Test
    void deploy_newServiceAlwaysBumpsVersion() {
        assertThat(deploy("Service A", 1)).isEqualTo(1);
        assertThat(deploy("Service B", 1)).isEqualTo(2);
        assertThat(deploy("Service C", 1)).isEqualTo(3);
    }

    @Test
    void getServices_snapshotCarriesForwardAllServices() {
        deploy("Service A", 1);  // sysVersion 1: [A=1]
        deploy("Service B", 2);  // sysVersion 2: [A=1, B=2]
        deploy("Service C", 3);  // sysVersion 3: [A=1, B=2, C=3]

        assertThat(getServices(3)).containsExactlyInAnyOrder(
                new ServiceVersionDto("Service A", 1),
                new ServiceVersionDto("Service B", 2),
                new ServiceVersionDto("Service C", 3));
    }

    @Test
    void getServices_unknownSystemVersion_returns404() {
        ResponseEntity<String> response = rest.getForEntity(
                "/services?systemVersion=99", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void deploy_blankServiceName_returns400() {
        ResponseEntity<String> response = rest.postForEntity(
                "/deploy", new DeployRequest("", 1), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void deploy_zeroVersion_returns400() {
        ResponseEntity<String> response = rest.postForEntity(
                "/deploy", new DeployRequest("Service A", 0), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void deploy_negativeVersion_returns400() {
        ResponseEntity<String> response = rest.postForEntity(
                "/deploy", new DeployRequest("Service A", -5), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private int deploy(String name, int version) {
        DeployResponse response = rest.postForObject(
                "/deploy", new DeployRequest(name, version), DeployResponse.class);
        assertThat(response).isNotNull();
        return response.systemVersionNumber();
    }

    private List<ServiceVersionDto> getServices(int systemVersion) {
        ResponseEntity<List<ServiceVersionDto>> response = rest.exchange(
                "/services?systemVersion=" + systemVersion,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }
}
