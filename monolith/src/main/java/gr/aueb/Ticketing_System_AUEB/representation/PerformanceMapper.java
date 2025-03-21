package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Performance;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta")
public abstract class PerformanceMapper
{
    public abstract PerformanceRepresentation toRepresentation(Performance p);

    public abstract Performance toPerformance(PerformanceRepresentation pr);
}
