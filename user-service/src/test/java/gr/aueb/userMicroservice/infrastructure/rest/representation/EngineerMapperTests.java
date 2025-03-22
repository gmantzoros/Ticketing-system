package gr.aueb.userMicroservice.infrastructure.rest.representation;

import gr.aueb.userMicroservice.domain.Engineer;
import gr.aueb.userMicroservice.domain.Performance;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Duration;
import java.util.ArrayList;

public class EngineerMapperTests
{
    //SUT
    private EngineerRepresentation _engineerRepr;
    private EngineerRepresentation _engineerRepr2;
    private Engineer _engineer3;
    private Engineer _engineer4;

    @BeforeEach
    public void setUp(){
        //Dependencies
        PerformanceRepresentation performanceRepr = new PerformanceRepresentation();
        performanceRepr.averageTime= Duration.ofMinutes(30);
        performanceRepr.rating = 4.5f;
        performanceRepr.solvedTickets=20;

        Performance performance = new Performance();
        performance.setAverageTime(Duration.ofMinutes(30));
        performance.setRating(4.5f);
        performance.setSolvedTickets(20);


        //Creating Representation
        _engineerRepr = new EngineerRepresentation();
        _engineerRepr.id = 8;
        _engineerRepr.firstName = "Bob";
        _engineerRepr.lastName  = "Smith";
        _engineerRepr.email     = "Bob@mail.com";
        _engineerRepr.userName  = "BobTheUser";
        _engineerRepr.password  = "securePassword123";
        _engineerRepr.performanceRepresentation = performanceRepr;
        _engineerRepr.softwareSystemId    = 101;

        _engineerRepr2 = new EngineerRepresentation();
        _engineerRepr2.id = 82;
        _engineerRepr2.firstName = "Bob2";
        _engineerRepr2.lastName = "Smith2";
        _engineerRepr2.email = "Bob2@mail.com";
        _engineerRepr2.userName = "BobTheUser2";
        _engineerRepr2.password = "securePassword1232";

        //Creating Engineers
        _engineer3 = new Engineer();
        _engineer3.setFirstName("Bob3");
        _engineer3.setLastName("Smith3");
        _engineer3.setEmail("Bob3@mail.com");
        _engineer3.setUserName("BobTheUser3");
        _engineer3.setPassword("securePassword1233");
        _engineer3.setPerformance(performance);
        _engineer3.setSoftwareSystemId(101);

        _engineer4 = new Engineer();
        _engineer4.setFirstName("Bob4");
        _engineer4.setLastName("Smith4");
        _engineer4.setEmail("Bob4@mail.com");
        _engineer4.setUserName("BobTheUser4");
        _engineer4.setPassword("securePassword1234");
    }

    @Test
    public void canMapEngineerRepresentation() {

        // Act
        var engineer = Mappers.getMapper(EngineerMapper.class).toEngineer(_engineerRepr);

        // Assert
        Assertions.assertNotNull(engineer);
        Assertions.assertEquals(_engineerRepr.firstName, engineer.getFirstName());
        Assertions.assertEquals(_engineerRepr.lastName, engineer.getLastName());
        Assertions.assertEquals(_engineerRepr.email, engineer.getEmail());
        Assertions.assertEquals(_engineerRepr.userName, engineer.getUserName());
        Assertions.assertEquals(_engineerRepr.password, engineer.getPassword());
        Assertions.assertEquals(_engineerRepr.softwareSystemId, engineer.getSoftwareSystemId());

        //Check performance field
        var perf = engineer.getPerformance();
        Assertions.assertNotNull(perf);
        Assertions.assertEquals(_engineerRepr.performanceRepresentation.solvedTickets, perf.getSolvedTickets());
        Assertions.assertEquals(_engineerRepr.performanceRepresentation.averageTime  , perf.getAverageTime());
        Assertions.assertEquals(_engineerRepr.performanceRepresentation.rating       , perf.getRating());

    }

    @Test
    public void canMapEngineerRepresentationList() {

        //Arrange
        var engReprList = new ArrayList<EngineerRepresentation>();
        engReprList.add(_engineerRepr);
        engReprList.add(_engineerRepr2);

        // Act
        var engineerList = Mappers.getMapper(EngineerMapper.class).toEngineerList(engReprList);

        // Assert
        Assertions.assertNotNull(engineerList);
        Assertions.assertEquals(2, engineerList.size());

        var engineer = engineerList.get(0);
        Assertions.assertEquals(_engineerRepr.firstName, engineer.getFirstName());
        Assertions.assertEquals(_engineerRepr.lastName , engineer.getLastName());
        Assertions.assertEquals(_engineerRepr.email    , engineer.getEmail());
        Assertions.assertEquals(_engineerRepr.userName , engineer.getUserName());
        Assertions.assertEquals(_engineerRepr.password , engineer.getPassword());
        Assertions.assertEquals(_engineerRepr.softwareSystemId, engineer.getSoftwareSystemId());

        var engineer2 = engineerList.get(1);
        Assertions.assertEquals(_engineerRepr2.firstName, engineer2.getFirstName());
        Assertions.assertEquals(_engineerRepr2.lastName , engineer2.getLastName());
        Assertions.assertEquals(_engineerRepr2.email    , engineer2.getEmail());
        Assertions.assertEquals(_engineerRepr2.userName , engineer2.getUserName());
        Assertions.assertEquals(_engineerRepr2.password , engineer2.getPassword());
        Assertions.assertEquals(_engineerRepr2.softwareSystemId, engineer2.getSoftwareSystemId());

        //check performance on the first element
        var perf = engineer.getPerformance();
        Assertions.assertNotNull(perf);
        Assertions.assertEquals(_engineerRepr.performanceRepresentation.solvedTickets, perf.getSolvedTickets());
        Assertions.assertEquals(_engineerRepr.performanceRepresentation.averageTime  , perf.getAverageTime());
        Assertions.assertEquals(_engineerRepr.performanceRepresentation.rating       , perf.getRating());

    }

    @Test
    public void canMapEngineer() {

        // Act
        var engineerRepr3 = Mappers.getMapper(EngineerMapper.class).toRepresentation(_engineer3);

        // Assert
        Assertions.assertNotNull(engineerRepr3);
        Assertions.assertEquals(_engineer3.getFirstName(), engineerRepr3.firstName);
        Assertions.assertEquals(_engineer3.getLastName() , engineerRepr3.lastName);
        Assertions.assertEquals(_engineer3.getEmail()    , engineerRepr3.email);
        Assertions.assertEquals(_engineer3.getUserName() , engineerRepr3.userName);
        Assertions.assertEquals(_engineer3.getSoftwareSystemId() , engineerRepr3.softwareSystemId);
        Assertions.assertNull(engineerRepr3.password); //Password should not be passed to the representation

        //Check performance representation field
        var perf = _engineer3.getPerformance();
        var perfRepr = engineerRepr3.performanceRepresentation;
        Assertions.assertNotNull(perfRepr);
        Assertions.assertEquals(perf.getAverageTime()  , perfRepr.averageTime);
        Assertions.assertEquals(perf.getRating()       , perfRepr.rating);
        Assertions.assertEquals(perf.getSolvedTickets(), perfRepr.solvedTickets);

    }

    @Test
    public void canMapEngineerList() {

        //Arrange
        var engList = new ArrayList<Engineer>();
        engList.add(_engineer3);
        engList.add(_engineer4);

        // Act
        var engineerReprList = Mappers.getMapper(EngineerMapper.class).toRepresentationList(engList);

        // Assert
        Assertions.assertNotNull(engineerReprList);
        Assertions.assertEquals(2, engineerReprList.size());

        var engineerRepr3 = engineerReprList.get(0);
        Assertions.assertEquals(_engineer3.getFirstName(), engineerRepr3.firstName);
        Assertions.assertEquals(_engineer3.getLastName() , engineerRepr3.lastName);
        Assertions.assertEquals(_engineer3.getEmail()    , engineerRepr3.email);
        Assertions.assertEquals(_engineer3.getUserName() , engineerRepr3.userName);
        Assertions.assertEquals(_engineer3.getSoftwareSystemId() , engineerRepr3.softwareSystemId);
        Assertions.assertNull(engineerRepr3.password); //Password should not be passed to the representation

        var engineerRepr4 = engineerReprList.get(1);
        Assertions.assertEquals(_engineer4.getFirstName(), engineerRepr4.firstName);
        Assertions.assertEquals(_engineer4.getLastName() , engineerRepr4.lastName);
        Assertions.assertEquals(_engineer4.getEmail()    , engineerRepr4.email);
        Assertions.assertEquals(_engineer4.getUserName() , engineerRepr4.userName);
        Assertions.assertEquals(_engineer4.getSoftwareSystemId() , engineerRepr4.softwareSystemId);
        Assertions.assertNull(engineerRepr4.password); //Password should not be passed to the representation

        //Check performance representation field
        var perf = _engineer3.getPerformance();
        var perfRepr = engineerRepr3.performanceRepresentation;
        Assertions.assertNotNull(perfRepr);
        Assertions.assertEquals(perf.getAverageTime()  , perfRepr.averageTime);
        Assertions.assertEquals(perf.getRating()       , perfRepr.rating);
        Assertions.assertEquals(perf.getSolvedTickets(), perfRepr.solvedTickets);

    }
}