package gr.aueb.Ticketing_System_AUEB.resource;

import static io.restassured.RestAssured.when;
import static io.restassured.RestAssured.given;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import gr.aueb.Ticketing_System_AUEB.IntegrationBase;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.common.mapper.TypeRef;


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

}
