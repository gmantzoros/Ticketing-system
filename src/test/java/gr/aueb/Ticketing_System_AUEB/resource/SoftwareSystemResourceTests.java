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

import java.util.List;
import java.util.Map;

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
    
    @Test
    public void testGetAllSoftwareSystems() {
    	// Test the GET endpoint
        var response = given()
            .when()
            .get(API_ROOT + System)
            .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .extract()
            .response();
        
        List<Map<String, Object>> softwareSystems = response.jsonPath().getList("$");
        Assertions.assertEquals(2, softwareSystems.size()); // 2 in the db
    }
    
    @Test
    public void testGetSystemById() {
    	        var response = given()
            .when()
            .get(API_ROOT + System + "/10001")
            .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .extract()
            .response();
        
        Map<String, Object> softwareSystem = response.jsonPath().getMap("$");
        Assertions.assertEquals("Ubuntu", softwareSystem.get("systemName")); //Already in db
    
    }
    
    @Test
	public void testGetSystemByIdWithNullId() {
		var response = given().when().get(API_ROOT + System + "/null").then().statusCode(400).extract().response();
	}
    
    @Test
	public void testGetSystemByIdWithNonExistentId() {
		var response = given().when().get(API_ROOT + System + "/53").then().statusCode(404).extract().response();
	}

}
