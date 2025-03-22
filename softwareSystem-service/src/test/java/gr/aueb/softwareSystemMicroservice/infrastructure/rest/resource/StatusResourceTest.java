package gr.aueb.softwareSystemMicroservice.infrastructure.rest.resource;

import static io.restassured.RestAssured.when;
import static io.restassured.RestAssured.given;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;


@QuarkusTest
public class StatusResourceTest
{
    public static String API_ROOT  = "http://localhost:8081";
    public static final String STATUS = "/status";

    @Test
    public void find() {
        when().get(API_ROOT + STATUS )
                .then()
                .statusCode(200);
    }

    @Test
    public void findst() {
        when().get(API_ROOT + STATUS + "/dummy")
                .then()
                .statusCode(200);
    }

}
