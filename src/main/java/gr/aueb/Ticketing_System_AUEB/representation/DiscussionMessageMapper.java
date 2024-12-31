package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.DiscussionMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class DiscussionMessageMapper
{
    // Entity to Representation
    @Mapping(source="dm.user.userName", target ="userName")
    public abstract DiscussionMessageRepresentation toRepresentation(DiscussionMessage dm);

    public abstract List<DiscussionMessageRepresentation> toRepresentationList(List<DiscussionMessage> dmList);

}
