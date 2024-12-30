package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class EngineerMapper {

    // Representation to Entity
    public abstract Engineer toEngineer(EngineerRepresentation engRepr);

    public abstract List<Engineer> toEngineerList(List<EngineerRepresentation> engReprList);

    // Entity to Representation
    @Mapping(target = "password", ignore = true) //When returning a representation the password is not mapped for safety
    public abstract EngineerRepresentation toRepresentation(Engineer eng);

    @Mapping(target = "password", ignore = true)
    public abstract List<EngineerRepresentation> toRepresentationList(List<Engineer> engList);

}