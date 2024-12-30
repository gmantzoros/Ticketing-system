package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class TicketMapper
{
    // Entity to Representation
    @Mapping(source="t.softwareSystem", target ="softwareSystem")
    @Mapping(source="t.engineer"      , target ="engineer")
    @Mapping(target = "engineer.password", ignore = true) //When returning a representation the password is not mapped for safety
    @Mapping(source="t.customer"      , target ="customer")
    @Mapping(target = "customer.password", ignore = true) //When returning a representation the password is not mapped for safety
    @Mapping(source="t.open", target ="isOpen")
    public abstract TicketRepresentation toRepresentationList(Ticket t);

    public abstract List<TicketRepresentation> toRepresentationList(List<Ticket> tList);
}
