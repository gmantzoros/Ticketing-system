package gr.aueb.softwareSystemMicroservice.infrastructure.rest.representation;

import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

public class SoftwareSystemMapperTests {
	
	@Test
    public void canMapSoftwareSystemRepresentation() {
		
        // Arrange
        var sysRepr = new SoftwareSystemRepresentation();
        sysRepr.id = 1;
        sysRepr.systemName = "Ubuntu";

        // Act
        var sys = Mappers.getMapper(SoftwareSystemMapper.class).toSoftSystem(sysRepr);

        // Assert
        Assertions.assertNotNull(sys);
        Assertions.assertEquals(sysRepr.systemName, sys.getSystemName());
        Assertions.assertEquals(sysRepr.id, sys.getId());
    }
	

    @Test
    public void canMapSoftwareSystem() {
        // Arrange
        var sys = new SoftwareSystem();
        sys.setId(1);
        sys.setSystemName("Ubuntu");

        // Act
        var sysRepr = Mappers.getMapper(SoftwareSystemMapper.class).toRepresentation(sys);

        // Assert
        Assertions.assertNotNull(sysRepr);
        Assertions.assertEquals(sys.getSystemName(), sysRepr.systemName);
        Assertions.assertEquals(sys.getId(), sysRepr.id);
    }
    @Test
    public void canMapSoftwareSystemRepresentationList() {
        // Arrange
        var sysRepr1 = new SoftwareSystemRepresentation();
        sysRepr1.id = 1;
        sysRepr1.systemName = "Ubuntu";

        var sysRepr2 = new SoftwareSystemRepresentation();
        sysRepr2.id = 2;
        sysRepr2.systemName = "Windows";

        List<SoftwareSystemRepresentation> sysReprList = Arrays.asList(sysRepr1, sysRepr2);

        // Act
        List<SoftwareSystem> sysList = Mappers.getMapper(SoftwareSystemMapper.class).toSoftSystemList(sysReprList);

        // Assert
        Assertions.assertNotNull(sysList);
        Assertions.assertEquals(2, sysList.size());
        Assertions.assertEquals(sysRepr1.systemName, sysList.get(0).getSystemName());
        Assertions.assertEquals(sysRepr1.id, sysList.get(0).getId());
        Assertions.assertEquals(sysRepr2.systemName, sysList.get(1).getSystemName());
        Assertions.assertEquals(sysRepr2.id, sysList.get(1).getId());
    }

    @Test
    public void canMapSoftwareSystemList() {
        // Arrange
        var sys1 = new SoftwareSystem();
        sys1.setId(1);
        sys1.setSystemName("Ubuntu");

        var sys2 = new SoftwareSystem();
        sys2.setId(2);
        sys2.setSystemName("Windows");

        List<SoftwareSystem> sysList = Arrays.asList(sys1, sys2);

        // Act
        List<SoftwareSystemRepresentation> sysReprList = Mappers.getMapper(SoftwareSystemMapper.class).toSoftSystemRepresentationList(sysList);

        // Assert
        Assertions.assertNotNull(sysReprList);
        Assertions.assertEquals(2, sysReprList.size());
        Assertions.assertEquals(sys1.getSystemName(), sysReprList.get(0).systemName);
        Assertions.assertEquals(sys1.getId(), sysReprList.get(0).id);
        Assertions.assertEquals(sys2.getSystemName(), sysReprList.get(1).systemName);
        Assertions.assertEquals(sys2.getId(), sysReprList.get(1).id);
    }
}
