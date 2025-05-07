package gr.aueb.softwareSystemMicroservice.infrastructure.rest.resource;

import gr.aueb.softwareSystemMicroservice.IntegrationBase;
import gr.aueb.softwareSystemMicroservice.infrastructure.client.UserClient;
import gr.aueb.softwareSystemMicroservice.infrastructure.persistence.SoftwareSystemRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;

@QuarkusTest
public class SoftwareSystemResourceTests extends IntegrationBase{
	
	//Note: 8081 is the default port that quarkus tests are run on
    public static String API_ROOT  = "http://localhost:9091";
    public static final String System = "/softwareSystem";
    
    @Inject
    private SoftwareSystemRepository softwareSystemRepository;

    @InjectMock
    @RestClient
    private UserClient _userClientMock;

    @BeforeEach
    public void setup2(){

        var webException = new WebApplicationException(" not found", 404);
        var processExcpetion = new ProcessingException("");

        // setup mock behavior
        Mockito.doNothing().when(_userClientMock).unassignEngineerSoftwareSystem(10001);
        Mockito.doThrow(processExcpetion)
                .when(_userClientMock).unassignEngineerSoftwareSystem(10003);

        Mockito.doThrow(webException).when(_userClientMock).unassignEngineerSoftwareSystem(9999);

    }

    private String _invalidSoftSysJson;
    @BeforeEach
    public void setup() {
        _invalidSoftSysJson = """
                    {
                        "SystemName": ""
                    }
                """;
    }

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
        //Another system was added to the db (3 already existed).
        Assertions.assertEquals(4,systemCount);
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
        //No system was added to the db (3 already existed).
        Assertions.assertEquals(3,systemCount);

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
        Assertions.assertEquals(3, softwareSystems.size()); // 3 in the db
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
    
    @Test
    @Transactional
    public void canUpdateSystemName() {
        // JSON payload to update the system name
        String updateSystemJson = """
            {
                "systemName": "Windows 11"
            }
        """;

        // Send PUT request and validate response
        //Update system name with ID: 10002
        given()
                .contentType(ContentType.JSON)
                .body(updateSystemJson)
                .when()
                .put(API_ROOT + System + "/10002")
                .then()
                .statusCode(204); // Assert the response status
    }
    
    @Test
    @Transactional
    public void cannotUpdateSystemNameWithNonExistentId() {
        // JSON payload to update the system name
        String updateSystemJson = """
            {
                "systemName": "Windows 11"
            }
        """;

        // Send PUT request and validate response
        //Update system name with ID: 10003 which does not exist
        given()
                .contentType(ContentType.JSON)
                .body(updateSystemJson)
                .when()
                .put(API_ROOT + System + "/10004")
                .then()
                .statusCode(404); // Assert the response status
    }
    
    @Test
    @Transactional
    public void cannotUpdateSystemNameWithNullName() {
        // JSON payload to update the system name with null name
        String updateSystemJson = """
            {
                "systemName": null
            }
        """;

        // Send PUT request and validate response
        //Update system name with ID: 10001 with null name
        given()
                .contentType(ContentType.JSON)
                .body(updateSystemJson)
                .when()
                .put(API_ROOT + System + "/10001")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateSystemWithNullRepresentation() {
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .body("null")
                .when()
                .put(API_ROOT + System + "/10001")
                .then()
                .statusCode(400); // Assert the response status
    }
    
    @Test
    @Transactional
    public void cannotUpdateSystemNameWithAlreadyExistingName() {
        // JSON payload to update the system name with already existing name
        String updateSystemJson = """
            {
                "systemName": "Ubuntu"
            }
        """;

        // Send PUT request and validate response
        //Update system name with ID: 10002 with the name of another existing name
        given()
                .contentType(ContentType.JSON)
                .body(updateSystemJson)
                .when()
                .put(API_ROOT + System + "/10002")
                .then()
                .statusCode(400); // Assert the response status
    }
    
    @Test
    @Transactional
    public void canUpdateSystemNameWithTheSameName() {
        // JSON payload to update the system name with its same name
        String updateSystemJson = """
            {
                "systemName": "Ubuntu"
            }
        """;

        // Send PUT request and validate response
        //Update system name with ID: 10001 with the same name
        given()
                .contentType(ContentType.JSON)
                .body(updateSystemJson)
                .when()
                .put(API_ROOT + System + "/10001")
                .then()
                .statusCode(204); // Assert the response status
    }

    //============= DELETE =============
    @Test
    @Transactional
    void canDeleteExistingSystem() {
    	
    	// count should be 3 at the start
    	Assertions.assertEquals(3, softwareSystemRepository.count());
    	
        // System existed before deletion
        Assertions.assertNotNull(softwareSystemRepository.findById(10001));

        when().delete(API_ROOT + System + "/10001")
                .then()
                .statusCode(204);
        	
        //count should be 2 now
        Assertions.assertEquals(2, softwareSystemRepository.count());
    }
    
    @Test
    @Transactional
    void cannotDeleteSystemWithInvalidId() {

        when().delete(API_ROOT + System + "/-4") // bad id
                .then()
                .statusCode(400);
    }
    
    @Test
    @Transactional
    void cannotDeleteSystemWithNonExistentId() {

        when().delete(API_ROOT + System + "/5000") //non existent id
                .then()
                .statusCode(404);
    }

    @Test
    void cannotDeleteSystemWithNonExistentIdWhenTimeoutOccurred() {

        when().delete(API_ROOT + System + "/10003") //non existent id
                .then()
                .statusCode(504);
    }


}
