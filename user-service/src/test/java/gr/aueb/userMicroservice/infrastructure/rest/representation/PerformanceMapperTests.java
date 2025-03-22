package gr.aueb.userMicroservice.infrastructure.rest.representation;

import gr.aueb.userMicroservice.domain.Performance;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Duration;

public class PerformanceMapperTests
{
    @Test
    public void canMapPerformanceRepresentation(){
        //Arrange
        var perfRepr = new PerformanceRepresentation();
        perfRepr.averageTime = Duration.ofMinutes(30);
        perfRepr.rating = 3.5f;
        perfRepr.solvedTickets = 7;

        //Act
        var perf = Mappers.getMapper( PerformanceMapper.class ).toPerformance(perfRepr);

        //Assert
        Assertions.assertNotNull(perf);
        Assertions.assertEquals(perfRepr.averageTime  , perf.getAverageTime());
        Assertions.assertEquals(perfRepr.rating       ,perf.getRating());
        Assertions.assertEquals(perfRepr.solvedTickets,perf.getSolvedTickets());

    }

    @Test
    public void canMapPerformance() {
        // Arrange
        var perf = new Performance();
        perf.setAverageTime(Duration.ofMinutes(45));
        perf.setRating(4.2f);
        perf.setSolvedTickets(15);

        // Act
        var perfRepr = Mappers.getMapper(PerformanceMapper.class).toRepresentation(perf);

        // Assert
        Assertions.assertNotNull(perfRepr);
        Assertions.assertEquals(perf.getAverageTime()  , perfRepr.averageTime);
        Assertions.assertEquals(perf.getRating()       , perfRepr.rating);
        Assertions.assertEquals(perf.getSolvedTickets(), perfRepr.solvedTickets);
    }

}
