package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import static io.restassured.RestAssured.given;

import io.quarkus.test.junit.QuarkusTest;


@QuarkusTest
public class StatusResourceTest
{
    public static String API_ROOT  = "http://localhost:8081";
    public static final String STATUS = "/status";

    /*@Test
    public void find() {
        when().get(API_ROOT + STATUS )
                .then()
                .statusCode(200);
    }*/

}
