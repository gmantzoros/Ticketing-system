package gr.aueb.userMicroservice.infrastructure.rest.representation;

import gr.aueb.userMicroservice.domain.Engineer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class EngineerMapper {

    // Representation to Entity
    @Mapping(source = "engRepr.performanceRepresentation", target ="performance")
    public abstract Engineer toEngineer(EngineerRepresentation engRepr);

    public abstract List<Engineer> toEngineerList(List<EngineerRepresentation> engReprList);

    // Entity to Representation
    @Mapping(target = "password", ignore = true) //When returning a representation the password is not mapped for safety
    @Mapping(source = "eng.performance"      , target ="performanceRepresentation")
    public abstract EngineerRepresentation toRepresentation(Engineer eng);

    @Mapping(target = "password", ignore = true)
    public abstract List<EngineerRepresentation> toRepresentationList(List<Engineer> engList);

}