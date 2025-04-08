package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import gr.aueb.ticketMicroservice.domain.DiscussionMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class DiscussionMessageMapper
{
    // Entity to Representation
    @Mapping(source="userId", target ="userId")
    @Mapping(source = "ticket.id", target = "ticketId")
    public abstract DiscussionMessageRepresentation toRepresentation(DiscussionMessage dm);

    @Mapping(source = "ticket.id", target = "ticketId")
    public abstract List<DiscussionMessageRepresentation> toRepresentationList(List<DiscussionMessage> dmList);

}
