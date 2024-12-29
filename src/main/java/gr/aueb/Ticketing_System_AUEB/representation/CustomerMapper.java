package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class CustomerMapper
{
    public abstract CustomerRepresentation toRepresentation(Customer c);
    public abstract List<CustomerRepresentation> toRepresentationList(List<Customer> cList);
}
