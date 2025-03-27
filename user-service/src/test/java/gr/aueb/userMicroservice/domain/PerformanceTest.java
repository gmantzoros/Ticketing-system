package gr.aueb.userMicroservice.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;


public class PerformanceTest {

	private Performance p1;
	
	@BeforeEach
	public void createPerformance(){
	        p1 = new Performance(5.4f, Duration.ofMinutes(45), 75);
	}
	
	@Test
	public void canGetPerformance() {
		
		float rating = p1.getRating();
        Duration averageTime = p1.getAverageTime();
        int solvedTickets = p1.getSolvedTickets();

        Assertions.assertEquals(5.4f,rating);
        Assertions.assertEquals(Duration.ofMinutes(45),averageTime);
        Assertions.assertEquals(75,solvedTickets);
	}
	
	@Test
	public void canSetPerformance() {
		
		p1.setRating(6.0f);
		p1.setAverageTime(Duration.ofHours(1));
		p1.setSolvedTickets(99);
		
		 Assertions.assertEquals(6.0f,p1.getRating());
	     Assertions.assertEquals(Duration.ofHours(1),p1.getAverageTime());
	     Assertions.assertEquals(99,p1.getSolvedTickets());
	}
}
