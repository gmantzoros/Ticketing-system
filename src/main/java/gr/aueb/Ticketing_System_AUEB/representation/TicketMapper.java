package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.AfterMapping;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class TicketMapper
{
    // Entity to Representation
    @Mapping(source="t.softwareSystem", target ="softwareSystem")
    @Mapping(source="t.engineer.userName"      , target ="engineer")
    @Mapping(source="t.customer.userName"      , target ="customer")
    @Mapping(source="t.open", target ="isOpen")
    public abstract TicketRepresentation toRepresentation(Ticket t);

    public abstract List<TicketRepresentation> toRepresentationList(List<Ticket> tList);
    
    //Representation to Entity
    @Mapping(source="r.softwareSystem", target ="softwareSystem")
    @Mapping(source="r.engineer"      , target ="engineer.userName")
    @Mapping(source="r.customer"      , target ="customer.userName")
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
