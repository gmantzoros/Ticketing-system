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
	
	@Test
	public void equalPerformances() {
		
		//Arrange
		Performance p2 = new Performance(5.4f,Duration.ofMinutes(45),75 );
		Performance p3 = new Performance(5.4f,Duration.ofMinutes(46),76 );
		Performance p4 = new Performance(5.4f,Duration.ofMinutes(45),77 );
		Performance p5 = new Performance(5.4f,Duration.ofMinutes(47),77 );
		Performance p6 = new Performance(5.7f,Duration.ofMinutes(45),77 );

		//Act - Assert

		// Test for objects with identical fields
		Assertions.assertEquals(p1, p2, "Objects with identical field values should be equal");
		// Test for objects with different field values
		Assertions.assertNotEquals(p1, p3, "Objects with different field values should not be equal");
		Assertions.assertNotEquals(p1, p4, "Objects with different field values should not be equal");
		Assertions.assertNotEquals(p1, p5, "Objects with different field values should not be equal");
		Assertions.assertNotEquals(p1, p6, "Objects with different field values should not be equal");
		// Test for comparison with null
		Assertions.assertNotEquals(null, p1, "An object should not be equal to null");
	}

	@Test
	public void testEqualsDifferentClass() {
		Performance performance = new Performance();
		String someOtherObject = "Not a performance object"; // Different class

		// This should return false since the objects are of different classes
        assertNotEquals(someOtherObject, performance);
	}

	@Test
	public void performanceCannotEqualWithNull() {

		//Arrange
		Performance p = new Performance(5.4f,Duration.ofMinutes(45),75 );

		//Act
		boolean result =  p.equals(null);

		//Assert
		Assertions.assertEquals(false,result);

	}

	@Test
	public void testRatingComparison() {
		Performance p4 = new Performance(Float.NaN, Duration.ofMinutes(45), 75);

		// Test for NaN comparison (should return false, NaN is not equal to anything including itself)
		Assertions.assertNotEquals(p1, p4, "NaN ratings should not be equal to any value");
	}

	@Test
	public void testHashCode() {
		// Create two identical objects
		Performance perf1 = new Performance();
		perf1.setRating(5);
		perf1.setAverageTime(Duration.ofHours(2));
		perf1.setSolvedTickets(10);

		Performance perf2 = new Performance();
		perf2.setRating(5);
		perf2.setAverageTime(Duration.ofHours(2));
		perf2.setSolvedTickets(10);

		// Ensure the hash codes are the same for identical objects
		Assertions.assertEquals(perf1.hashCode(), perf2.hashCode(),
				"Hash codes should be the same for objects with identical field values.");

		// Modify performance to have different values
		perf2.setRating(4);

		// Ensure the hash codes are different for objects with different field values
		Assertions.assertNotEquals(perf1.hashCode(), perf2.hashCode(),
				"Hash codes should be different when the objects have different field values.");
	}

}
