package gr.aueb.userMicroservice.infrastructure.rest.representation;

import gr.aueb.userMicroservice.domain.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class CustomerMapper
{
    // Representation to Entity
    public abstract Customer toCustomer(CustomerRepresentation cr);

    public abstract List<Customer> toCustomerList(List<CustomerRepresentation> crList);


    // Entity to Representation
    @Mapping(target = "password", ignore = true) //When returning a representation the password is not mapped for safety
    public abstract CustomerRepresentation toRepresentation(Customer c);

    @Mapping(target = "password", ignore = true)
    public abstract List<CustomerRepresentation> toRepresentationList(List<Customer> cList);
}
