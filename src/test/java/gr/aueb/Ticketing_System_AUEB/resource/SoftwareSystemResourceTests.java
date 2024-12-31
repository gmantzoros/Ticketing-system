package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class SoftwareSystemResourceTests extends IntegrationBase{
	
	public static String API_ROOT  = "http://localhost:8081";
    public static final String System = "/softwareSystem";
    
    @Inject
    private SoftwareSystemRepository softwareSystemRepository;
    
    @Test
    public void testCreateSoftwareSystem() {
        String json = "{ \"systemName\": \"TestSystem\" }";

        given()
            .contentType(ContentType.JSON)
            .body(json)
            .when()
            .post(API_ROOT + System)
            .then()
            .statusCode(201);

        Assertions.assertNotNull(softwareSystemRepository.find("systemName","TestSystem").firstResult());
        
        var systemCount = softwareSystemRepository.count();
        Assertions.assertEquals(3,systemCount); //Another system was added to the db (2 already existed).
    }
    
    @Test
    public void testCreateSoftwareSystemWithNullName() {
        String json = "{ \"systemName\": null }";

        given()
            .contentType(ContentType.JSON)
            .body(json)
            .when()
            .post(API_ROOT + System)
            .then()
            .statusCode(400);
        
        var systemCount = softwareSystemRepository.count();
        Assertions.assertEquals(2,systemCount); //No system was added to the db (2 already existed).
        
    }
    
    @Test
    public void testCreateSoftwareSystemWithExistingName() {
        String json = "{ \"systemName\": \"ExistingSystem\" }";

        // Create the initial system
        given()
            .contentType(ContentType.JSON)
            .body(json)
            .when()
            .post(API_ROOT + System)
            .then()
            .statusCode(201);

        // Try to create the same system again
        given()
            .contentType(ContentType.JSON)
            .body(json)
            .when()
            .post(API_ROOT + System)
            .then()
            .statusCode(400);
    }

}
