package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;

public class EngineerMapperTests
{
    private EngineerRepresentation _engineerRepr;
    private EngineerRepresentation _engineerRepr2;
    private Engineer _engineer3;
    private Engineer _engineer4;

    @BeforeEach
    public void setUp(){
        //Creating Representation
        _engineerRepr = new EngineerRepresentation();
        _engineerRepr.id = 8;
        _engineerRepr.firstName = "Bob";
        _engineerRepr.lastName = "Smith";
        _engineerRepr.email = "Bob@mail.com";
        _engineerRepr.userName = "BobTheUser";
        _engineerRepr.password = "securePassword123";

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

        var engineer2 = engineerList.get(1);
        Assertions.assertEquals(_engineerRepr2.firstName, engineer2.getFirstName());
        Assertions.assertEquals(_engineerRepr2.lastName , engineer2.getLastName());
        Assertions.assertEquals(_engineerRepr2.email    , engineer2.getEmail());
        Assertions.assertEquals(_engineerRepr2.userName , engineer2.getUserName());
        Assertions.assertEquals(_engineerRepr2.password , engineer2.getPassword());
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
        Assertions.assertNull(engineerRepr3.password); //Password should not be passed to the representation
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
        Assertions.assertNull(engineerRepr3.password); //Password should not be passed to the representation

        var engineerRepr4 = engineerReprList.get(1);
        Assertions.assertEquals(_engineer4.getFirstName(), engineerRepr4.firstName);
        Assertions.assertEquals(_engineer4.getLastName() , engineerRepr4.lastName);
        Assertions.assertEquals(_engineer4.getEmail()    , engineerRepr4.email);
        Assertions.assertEquals(_engineer4.getUserName() , engineerRepr4.userName);
        Assertions.assertNull(engineerRepr4.password); //Password should not be passed to the representation
    }
}
