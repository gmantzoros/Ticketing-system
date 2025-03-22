package gr.aueb.softwareSystemMicroservice.infrastructure.rest.representation;

import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public abstract class SoftwareSystemMapper {
	
	@Mapping(source = "id", target = "id")
	@Mapping(source = "systemName", target = "systemName")
	public abstract SoftwareSystem toSoftSystem(SoftwareSystemRepresentation sr);
	
	@Mapping(source = "id", target = "id")
	@Mapping(source = "systemName", target = "systemName")
	public abstract SoftwareSystemRepresentation toRepresentation(SoftwareSystem s);
	
	//@IterableMapping(elementTargetType = SoftwareSystem.class)
	@Mapping(source = "id", target = "id")
	@Mapping(source = "systemName", target = "systemName")
    public abstract List<SoftwareSystem> toSoftSystemList(List<SoftwareSystemRepresentation> srList);
	
	//@IterableMapping(elementTargetType = SoftwareSystemRepresentation.class)
	@Mapping(source = "id", target = "id")
	@Mapping(source = "systemName", target = "systemName")
    public abstract List<SoftwareSystemRepresentation> toSoftSystemRepresentationList(List<SoftwareSystem> sList);
}
