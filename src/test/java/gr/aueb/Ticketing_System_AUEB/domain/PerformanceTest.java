package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Duration;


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
	
	@Test
	public void equalPerformances() {
		
		Performance p2 = new Performance(5.4f,Duration.ofMinutes(45),75 );
		Performance p3 = new Performance(5.4f,Duration.ofMinutes(46),76 );
		
		Assertions.assertEquals(p1,p2);
		Assertions.assertNotEquals(p1,p3);
		
	}
}
