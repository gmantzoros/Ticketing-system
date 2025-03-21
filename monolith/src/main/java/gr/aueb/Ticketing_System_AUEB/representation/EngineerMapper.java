package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class EngineerMapper {

    // Representation to Entity
    @Mapping(source = "engRepr.performanceRepresentation", target ="performance")
    @Mapping(source = "engRepr.softSystRepresentation"   , target= "system")
    public abstract Engineer toEngineer(EngineerRepresentation engRepr);

    public abstract List<Engineer> toEngineerList(List<EngineerRepresentation> engReprList);

    // Entity to Representation
    @Mapping(target = "password", ignore = true) //When returning a representation the password is not mapped for safety
    @Mapping(source = "eng.performance"      , target ="performanceRepresentation")
    @Mapping(source = "eng.system"           , target= "softSystRepresentation")
    public abstract EngineerRepresentation toRepresentation(Engineer eng);

    @Mapping(target = "password", ignore = true)
    public abstract List<EngineerRepresentation> toRepresentationList(List<Engineer> engList);

}