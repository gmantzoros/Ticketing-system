package gr.aueb.userMicroservice.infrastructure.rest.representation;


import gr.aueb.userMicroservice.domain.Performance;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta")
public abstract class PerformanceMapper
{
    public abstract PerformanceRepresentation toRepresentation(Performance p);

    public abstract Performance toPerformance(PerformanceRepresentation pr);
}
