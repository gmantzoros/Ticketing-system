package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import java.time.Duration;

public class PerformanceRepresentation
{
    public float rating;
    public Duration averageTime;
    public int solvedTickets;

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public PerformanceRepresentation(){}
}
