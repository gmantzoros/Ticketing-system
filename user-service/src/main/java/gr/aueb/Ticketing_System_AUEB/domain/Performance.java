package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Duration;
import java.util.Objects;

@Embeddable
public class Performance {
	
	@Column(name = "rating", length = 10, nullable = true)
	private float rating;
	
	@Column(name = "average_time", length = 10, nullable = true)
    private Duration averageTime; 
    
	@Column(name = "solved_tickets", length = 30, nullable = true)
    private int solvedTickets;
    
	/**
     * Default constructor of Performance
     */
    public Performance() {
    }
    
    /**
     * Helper constructor of Performance
     * @param rating The rating of the engineer
     * @param averageTime The average time it took for each Ticket to be solved
     * @param solvedTickets The number of tickets solved
     */
    public Performance(float rating, Duration averageTime, int solvedTickets) {
        this.rating = rating;
        this.averageTime = averageTime;
        this.solvedTickets = solvedTickets;
    }
    
    //getters and setters
    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    
    public Duration getAverageTime() {
        return averageTime;
    }

    public void setAverageTime(Duration averageTime) {
        this.averageTime = averageTime;
    }

    
    public int getSolvedTickets() {
        return solvedTickets;
    }

    public void setSolvedTickets(int solvedTickets) {
        this.solvedTickets = solvedTickets;
    }
    
    // rating needs Float.compare and solvedTickets needs ==
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Performance that = (Performance) o;
        return Float.compare(that.rating, rating) == 0 && 
                averageTime.equals(that.averageTime) &&   
                solvedTickets == that.solvedTickets; 
    }

    @Override
    public int hashCode() {
        return Objects.hash(rating, averageTime, solvedTickets);
    }

}
