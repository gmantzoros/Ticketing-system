package gr.aueb.userMicroservice.infrastructure.rest.resource;


import gr.aueb.userMicroservice.IntegrationBase;
import gr.aueb.userMicroservice.infrastructure.client.SoftwareSystemClient;
import gr.aueb.userMicroservice.infrastructure.client.SoftwareSystemRepresentation;
import gr.aueb.userMicroservice.infrastructure.client.TicketClient;
import gr.aueb.userMicroservice.infrastructure.persistence.UserRepository;
import gr.aueb.userMicroservice.infrastructure.rest.representation.PerformanceRepresentation;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class UserResourceTests extends IntegrationBase
{
    public static String API_ROOT  = "http://localhost:8081";
    public static final String USER = "/user";

    private String _customerJsonFull;
    private String _customerJsonInvalidPw;
    private String _engJsonFull;
    private String _engJsonInvalid;
    private String _userUpdatedJsonFull;
    private String _userJsonExistingUserName;

    private final UserRepository _userRepo =  new UserRepository();

    @InjectMock
    @RestClient
    private SoftwareSystemClient _softwareSystemClientMock;

    @InjectMock
    @RestClient
    private TicketClient _ticketClientMock;

    @BeforeEach
    public void setup2() {

        // setup mock behavior - software system client
        var softSysRepr = new SoftwareSystemRepresentation();
        softSysRepr.id = 10002;
        softSysRepr.systemName="Ubuntu";

        Mockito.when(_softwareSystemClientMock.getSystemById("10001"))
                .thenThrow(new ProcessingException(""));

        Mockito.when(_softwareSystemClientMock.getSystemById("10002"))
                .thenReturn(softSysRepr);

        Mockito.when(_softwareSystemClientMock.getSystemById("9999"))
                .thenThrow(new WebApplicationException("System not found", 404));

        // setup mock behavior - ticket client
        var performanceRepr = new PerformanceRepresentation();
        performanceRepr.averageTime = Duration.ofMinutes(60);
        performanceRepr.solvedTickets = 5;
        performanceRepr.rating = 4f;

        Mockito.when(_ticketClientMock.getPerformanceByEngineerId(10005))
                .thenReturn(performanceRepr);

        Mockito.when(_ticketClientMock.getPerformanceByEngineerId(10006))
                .thenThrow(new WebApplicationException("Engineer performance not found", 404));

        Mockito.when(_ticketClientMock.deleteOpenTicketsOfCustomer(10003))
                .thenThrow(new ProcessingException(""));

        Mockito.when(_ticketClientMock.unassignOpenTicketsOfEngineer(10006))
                .thenThrow(new ProcessingException(""));
    }


    @BeforeEach
    public void setup(){
        _customerJsonFull = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "myPassword"
            }
        """;

        _customerJsonInvalidPw = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "myP"
            }
        """;

        _userUpdatedJsonFull = """
            {
                "firstName": "Jeffrey",
                "lastName": "Doe",
                "email": "jeffrey@mail.com",
                "userName": "jeffreyUser",
                "password": "myPasswordJBEST"
            }
        """;

        _userJsonExistingUserName = """
            {
                "firstName": "Jeffrey",
                "lastName": "Doe",
                "email": "jeffrey@mail.com",
                "userName": "BobTheUser",
                "password": "myPasswordJBEST"
            }
        """;

        _engJsonFull = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "myPassword"
            }
        """;

        _engJsonInvalid = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@ma3il.com",
                "userName": "johndoe",
                "password": "myPassword"
            }
        """;
    }

    //====================CREATE====================================
    @Test
    public void importIsOK(){
        var userCount = _userRepo.count();
        Assertions.assertEquals(6,userCount);

        var engineer = _userRepo.getEngineerById(10004);
        Assertions.assertNotNull(engineer);
        Assertions.assertEquals(10001, engineer.getSoftwareSystemId());

        var customer = _userRepo.getCustomerById(10002);
        Assertions.assertNotNull(customer);
        Assertions.assertEquals("Bob", customer.getFirstName());
    }

    @Test
    @Transactional
    public void canCreateCustomer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(201); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(7,userCount); //Another user was added to the db
    }

    @Test
    @Transactional
    public void cannotCreateInvalidCustomer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonInvalidPw)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateCustomerWithNullRepresentation()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body("null")
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateCustomerWithExistingUserName()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_userJsonExistingUserName)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateDuplicateCustomer()
    {
        // First attempt will succeed
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(201); // Assert the response status

        // Second try will fail
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(400); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(7,userCount); //Another user was added to the db
    }

    @Test
    @Transactional
    public void canCreateEngineer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_engJsonFull)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(201); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(7,userCount); //Another user was added to the db
    }
    @Test
    @Transactional
    public void cannotCreateEngineerWithNullRepresentation()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body("null")
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(400); // Assert the response status

        //USer count is the same
        var userCount = _userRepo.count();
        Assertions.assertEquals(6,userCount); //Another user was added to the db
    }


    @Test
    @Transactional
    public void cannotCreateInvalidEngineer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_engJsonInvalid)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateEngineerWithExistingUserName()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_userJsonExistingUserName)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(400); // Assert the response status
    }


    @Test
    @Transactional
    public void cannotCreateDuplicateEngineer()
    {
        // First attempt will succeed
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(201); // Assert the response status

        // Second try will fail
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(400); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(7,userCount); //Another user was added to the db
    }

    //====================READ====================================
    @Test
    public void canGetCustomers()
    {
        assertEquals(6,_userRepo.count());

        when().get(API_ROOT + USER + "/customer")
                .then()
                .statusCode(200);
    }


    @Test
    @Transactional
    public void canGetCustomerWithCorrectId()
    {
        when().get(API_ROOT + USER + "/customer/10002")
                .then()
                .statusCode(200)                          //Should return 200 OK
                .body("id",equalTo(10002))
                .body("firstName",equalTo("Bob")) //Should be the correct object
                .body("password",equalTo(null));  //Should not expose the password
    }

    @Test
    @Transactional
    public void cannotGetCustomerWithInvalidId()
    {
        when().get(API_ROOT + USER + "/customer/10004")
                .then()
                .statusCode(404); // Assert the response status
    }


    @Test
    public void canGetEngineers()
    {
        when().get(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(200);
    }

    @Test
    @Transactional
    public void canGetEngineerWithCorrectId()
    {
        when().get(API_ROOT + USER + "/engineer/10004")
                .then()
                .statusCode(200)
                .body("id",equalTo(10004))
                .body("firstName",equalTo("Nikos")) //Should be the correct object
                .body("password",equalTo(null));  //Should not expose the password;
    }

    @Test
    @Transactional
    public void cannotGetEngineerWithInvalidId()
    {
        when().get(API_ROOT + USER + "/engineer/10002")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    public void cannotGetAssignedEngineersWithInvalidSystemId(){
        when().get(API_ROOT + USER + "/engineer/assign/-1")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    public void canGetAssignedEngineersWithValidSystemId(){
        when().get(API_ROOT + USER + "/engineer/assign/10002")
                .then()
                .statusCode(200); // Assert the response status
    }

    @Test
    public void cannotGetAssignedEngineersWithNonExistentSystemId(){
        when().get(API_ROOT + USER + "/engineer/assign/999")
                .then()
                .statusCode(404); // Assert the response status
    }

    //====================UPDATE====================================
    @Test
    @Transactional
    public void cannotUpdateEngineerWithInvalidId()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/engineer/-2")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateEngineerWithExistingUserName()
    {
        given().contentType(ContentType.JSON).body(_userJsonExistingUserName)
                .when().put(API_ROOT + USER + "/engineer/10004")//correct engineer id
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateEngineerWithCustomerId()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/engineer/10002")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateEngineerWithNonExistentId()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/engineer/102")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void canUpdateEngineer()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/engineer/10004")
                .then()
                .statusCode(204); // Assert the response status

        //Check the dB for the updated value
        var engineer = _userRepo.getEngineerById(10004);
        Assertions.assertNotNull(engineer);
        Assertions.assertEquals("Jeffrey", engineer.getFirstName());
    }

    @Test
    @Transactional
    public void cannotUpdateCustomerWithInvalidId()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/customer/-2")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateCustomerWithExistingUserName()
    {
        given().contentType(ContentType.JSON).body(_userJsonExistingUserName)
                .when().put(API_ROOT + USER + "/customer/10002")//correct customer id
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateCustomerWithEngineerId()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/customer/10004")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateCustomerWithNonExistentId()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/engineer/102")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void canUpdateCustomer()
    {
        given().contentType(ContentType.JSON).body(_userUpdatedJsonFull)
                .when().put(API_ROOT + USER + "/customer/10002")
                .then()
                .statusCode(204); // Assert the response status

        //Check the dB for the updated value
        var customer = _userRepo.getCustomerById(10002);
        Assertions.assertNotNull(customer);
        Assertions.assertEquals("Jeffrey", customer.getFirstName());
    }

    //==================== UPDATING ENGINEER'S SYSTEM ====================================

    @Test
    void canUpdateSoftSysWithExistingSystemId() {

        //engineer and soft sys both exist
        when().put(API_ROOT + USER + "/engineer/10004/softSystem/10002")
                .then()
                .statusCode(204);
    }

    @Test
    void cannotUpdateSoftSysWithNonExistentSystemId() {

        //engineer exists but not soft sys
        when().put(API_ROOT + USER + "/engineer/10004/softSystem/9999")
                .then()
                .statusCode(404);
    }


    @Test
    void cannotUpdateSoftSysWithCustomerId() {

        when().put(API_ROOT + USER + "/engineer/10002/softSystem/10001")
                .then()
                .statusCode(404);
    }

    @Test
    void cannotUpdateSoftSysWithInvalidEngineerId() {

        when().put(API_ROOT + USER + "/engineer/-2/softSystem/10001")
                .then()
                .statusCode(400);
    }

    @Test
    void cannotUpdateSoftSysWithInvalidSystemId() {

        when().put(API_ROOT + USER + "/engineer/10004/softSystem/-2")
                .then()
                .statusCode(400);
    }

    @Test
    void cannotUpdateSoftSysOnTimeout() {

        // soft sys 10001 mocked to simulate a timeout case
        when().put(API_ROOT + USER + "/engineer/10004/softSystem/10001")
                .then()
                .statusCode(504);
    }



    //==================== UNASSIGN SYSTEM ====================================
    @Test
    void canUnassignSoftSysWithValidId() {

        when().put(API_ROOT + USER + "/engineer/unassignSystem/10001")
                .then()
                .statusCode(204);

        //Verify the unassignment
        //NOte: Engineer with id 10004 had the system with id 10001
        var engineerAfter = _userRepo.getEngineerById(10004);
        assertEquals(0, engineerAfter.getSoftwareSystemId());
    }

    @Test
    void cannotUnassignSoftSysWithInvalidSystemId() {

        when().put(API_ROOT + USER + "/engineer/unassignSystem/-2")
                .then()
                .statusCode(400);
    }

    //==================== PERFORMANCE UPDATES ====================================
    @Test
    void cannotUpdatePerformanceWithInvalidId() {

        when().get(API_ROOT + USER + "/engineer/-49/performance")
                .then()
                .statusCode(400);
    }

    @Test
    void cannotUpdatePerformanceWithCustomerId() {

        when().get(API_ROOT + USER + "/engineer/10002/performance")
                .then()
                .statusCode(404);
    }

    @Test
    void canUpdatePerformance() {
        // Note: Engineer #10005 has 2 closed tickets in the seeded dB
        when().get(API_ROOT + USER + "/engineer/10005/performance")
                .then()
                .statusCode(204);

        //Verify that the new performance is in the dB
        var performanceInDb = _userRepo.getEngineerPerformance(10005);
        Assertions.assertEquals(5,performanceInDb.getSolvedTickets());
        Assertions.assertEquals(4f,performanceInDb.getRating());
        Assertions.assertEquals(Duration.ofMinutes(60),performanceInDb.getAverageTime());
    }


    @Test
    void cannotUpdatePerformanceOfEngineerWithNoClosedTickets() {

        // Note: Engineer #10004 has no closed tickets in the seeded dB, but the request is still valid
        when().get(API_ROOT + USER + "/engineer/10004/performance")
                .then()
                .statusCode(204);
    }

    //================LOGIN=====================
    @Test
    @Transactional
    public void canLoginUser() {
        String loginJson = """
    {
        "userName": "Nikos1",
        "password": "Nikospass"
    }
    """;

        given()
                .contentType(ContentType.JSON)
                .body(loginJson)
                .when()
                .post(API_ROOT + USER + "/login")
                .then()
                .statusCode(200)
                .body(equalTo("User exists and is logged in."));
    }

    @Test
    @Transactional
    public void cannotLoginWithInvalidCredentials() {
        String loginJson = """
    {
        "userName": "Nikos1",
        "password": "NikospassX"
    }
    """;

        given()
                .contentType(ContentType.JSON)
                .body(loginJson)
                .when()
                .post(API_ROOT + USER + "/login")
                .then()
                .statusCode(404);
    }

    @Test
    @Transactional
    public void cannotLoginWithNullUsername() {
        String loginJson = """
    {
        "userName": null,
        "password": "myPassword"
    }
    """;

        given()
                .contentType(ContentType.JSON)
                .body(loginJson)
                .when()
                .post(API_ROOT + USER + "/login")
                .then()
                .statusCode(400)
                .body(equalTo("Invalid login request."));
    }

    @Test
    @Transactional
    public void cannotLoginWithNullPassword() {
        String loginJson = """
    {
        "userName": "johndoe",
        "password": null
    }
    """;

        given()
                .contentType(ContentType.JSON)
                .body(loginJson)
                .when()
                .post(API_ROOT + USER + "/login")
                .then()
                .statusCode(400)
                .body(equalTo("Invalid login request."));
    }

    @Test
    @Transactional
    public void cannotLoginWithNullLoginRepresentation() {

        given()
                .contentType(ContentType.JSON)
                .body("null")
                .when()
                .post(API_ROOT + USER + "/login")
                .then()
                .statusCode(400);
    }

    //================DELETE=====================
    @Test
    void cannotDeleteEngineerWithCustomerId() {

        when().delete(API_ROOT + USER + "/engineer/10002")
                .then()
                .statusCode(404);
    }

    @Test
    void cannotDeleteEngineerWithInvalidId() {

        when().delete(API_ROOT + USER + "/engineer/-49")
                .then()
                .statusCode(400);
    }
    @Test
    void canDeleteExistingEngineer() {

        // Engineer existed before deletion
        Assertions.assertNotNull(_userRepo.getEngineerById(10004));

        when().delete(API_ROOT + USER + "/engineer/10004")
                .then()
                .statusCode(204);

        //Double-Check dB that engineer does not exist anymore
        Assertions.assertNull(_userRepo.getEngineerById(10004));
    }

    @Test
    void cannotDeleteCustomerWithEngineerId() {

        when().delete(API_ROOT + USER + "/customer/10004")
                .then()
                .statusCode(404);
    }

    @Test
    void cannotDeleteCustomerWithInvalidId() {

        when().delete(API_ROOT + USER + "/customer/-49")
                .then()
                .statusCode(400);
    }
    @Test
    void canDeleteExistingCustomer() {

        //Customer existed before deletion
        Assertions.assertNotNull(_userRepo.getCustomerById(10002));

        when().delete(API_ROOT + USER + "/customer/10002")
                .then()
                .statusCode(204);

        //Double-Check dB that customer does not exist anymore
        Assertions.assertNull(_userRepo.getCustomerById(10002));
    }

    @Test
    void cannotDeleteCustomerOnTimeout() {

        //Customer existed before deletion
        Assertions.assertNotNull(_userRepo.getCustomerById(10003));

        when().delete(API_ROOT + USER + "/customer/10003")
                .then()
                .statusCode(504);

        //Double-Check dB that customer still exists
        Assertions.assertNotNull(_userRepo.getCustomerById(10003));
    }

    @Test
    void cannotDeleteEngineerOnTimeout() {

        //Engineer existed before deletion
        Assertions.assertNotNull(_userRepo.getEngineerById(10006));

        when().delete(API_ROOT + USER + "/engineer/10006")
                .then()
                .statusCode(504);

        //Double-Check dB that the engineer still exists
        Assertions.assertNotNull(_userRepo.getEngineerById(10006));
    }
}
