package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import gr.aueb.ticketMicroservice.domain.Ticket;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class TicketMapper
{
    // Entity to Representation
    @Mapping(source="t.softwareSystemId", target ="softwareSystemId")
    @Mapping(source="t.engineerId"      , target ="engineerId")
    @Mapping(source="t.customerId"      , target ="customerId")
    @Mapping(source="t.open", target ="isOpen")
    public abstract TicketRepresentation toRepresentation(Ticket t);

    public abstract List<TicketRepresentation> toRepresentationList(List<Ticket> tList);
    
    //Representation to Entity
    @Mapping(source="r.softwareSystemId", target ="softwareSystemId")
    @Mapping(source="r.engineerId"      , target ="engineerId")
    @Mapping(source="r.customerId"      , target ="customerId")
    @Mapping(source="r.createdTime", target ="createdTime")
    @Mapping(source="r.closedTime", target ="closedTime")
    @Mapping(source="r.isOpen", target ="open")
    public abstract Ticket toEntity(TicketRepresentation r);

    public abstract List<Ticket> toEntityList(List<TicketRepresentation> rList);
    
    @AfterMapping
    protected void ensureClosedTime(@MappingTarget Ticket ticket, TicketRepresentation representation) {
        if (!representation.isOpen && representation.closedTime == null) {
            throw new IllegalArgumentException("Closed time cannot be null when the ticket is closed (isOpen is false)");
        }
    }
}
