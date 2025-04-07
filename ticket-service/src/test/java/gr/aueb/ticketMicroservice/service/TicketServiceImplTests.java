package gr.aueb.ticketMicroservice.service;

import gr.aueb.ticketMicroservice.IntegrationBase;
import gr.aueb.ticketMicroservice.domain.DiscussionMessage;
import gr.aueb.ticketMicroservice.domain.Task;
import gr.aueb.ticketMicroservice.domain.Ticket;
import gr.aueb.ticketMicroservice.infrastructure.client.*;
import gr.aueb.ticketMicroservice.infrastructure.persistence.TicketRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import util.CallServiceResult;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@QuarkusTest
public class TicketServiceImplTests extends IntegrationBase {

    //SUT
    @Inject
    private TicketServiceImpl _ticketService;

    @InjectMock
    @RestClient
    private SoftwareSystemClient _softwareSystemClientMock;

    @InjectMock
    @RestClient
    private UserClient _userClientMock;

    private final TicketRepository _ticketRepo =  new TicketRepository();


    @BeforeEach
    public void setup() {

        // setup software system mock
        var softSysRepr = new SoftwareSystemRepresentation();
        softSysRepr.id = 10002;
        softSysRepr.systemName="Ubuntu";

        Mockito.when(_softwareSystemClientMock.getSystemById(10001))
                .thenThrow( new ProcessingException(""));

        Mockito.when(_softwareSystemClientMock.getSystemById(10002))
                .thenReturn(softSysRepr);

        Mockito.when(_softwareSystemClientMock.getSystemById(9999))
                .thenThrow(new WebApplicationException("System not found", 404));

        // setup user mock
        var customerRepr = new CustomerRepresentation();

        Mockito.when(_userClientMock.getCustomerById(20001))
                .thenThrow( new ProcessingException(""));

        Mockito.when(_userClientMock.getCustomerById(20002))
                .thenReturn(customerRepr);

        Mockito.when(_userClientMock.getCustomerById(9999))
                .thenThrow(new WebApplicationException("customer not found", 404));

        var engineerRepr = new EngineerRepresentation();

        Mockito.when(_userClientMock.getEngineerById(20001))
                .thenThrow( new ProcessingException(""));

        Mockito.when(_userClientMock.getEngineerById(10004))
                .thenReturn(engineerRepr);

        Mockito.when(_userClientMock.getEngineerById(9999))
                .thenThrow(new WebApplicationException("engineer not found", 404));
    }


    //========== Test evaluation of ids ============================
    @Test
    public void canCatchProcessingExceptionOnSoftSysEvaluation() {
        var result = _ticketService.evaluateSoftSysId(10001);
        Assertions.assertEquals(CallServiceResult.TIMEOUT, result);
    }
    @Test
    public void canCatchWebExceptionOnSoftSysEvaluation() {
        var result = _ticketService.evaluateSoftSysId(9999);
        Assertions.assertEquals(CallServiceResult.FAILURE, result);
    }

    @Test
    public void canVerifyExistenceOfSoftSys() {
        var result = _ticketService.evaluateSoftSysId(10002);
        Assertions.assertEquals(CallServiceResult.SUCCESS, result);
    }


    @Test
    public void canCatchProcessingExceptionOnCustomerEvaluation() {
        var result = _ticketService.evaluateCustomerId(20001);
        Assertions.assertEquals(CallServiceResult.TIMEOUT, result);
    }

    @Test
    public void canCatchWebExceptionOnCustomerEvaluation() {
        var result = _ticketService.evaluateCustomerId(9999);
        Assertions.assertEquals(CallServiceResult.FAILURE, result);
    }

    @Test
    public void canVerifyExistenceOfEngineer() {
        var result = _ticketService.evaluateEngineerId(10004);
        Assertions.assertEquals(CallServiceResult.SUCCESS, result);
    }

    @Test
    public void canCatchProcessingExceptionOnEngineerEvaluation() {
        var result = _ticketService.evaluateCustomerId(20001);
        Assertions.assertEquals(CallServiceResult.TIMEOUT, result);
    }

    @Test
    public void canCatchWebExceptionOnEngineerEvaluation() {
        var result = _ticketService.evaluateCustomerId(9999);
        Assertions.assertEquals(CallServiceResult.FAILURE, result);
    }

    @Test
    public void canVerifyExistenceOfCustomer() {

        var result = _ticketService.evaluateCustomerId(20002);

        Assertions.assertEquals(CallServiceResult.SUCCESS, result);
    }


    //========== Test Getting Tickets ============================
    @Test
    public void testGetTickets() {
        // Act
        List<Ticket> tickets = _ticketService.getTickets();

        // Assert
        Assertions.assertNotNull(tickets, "Ticket list should not be null");
        Assertions.assertFalse(tickets.isEmpty(), "Ticket list should not be empty");
        Assertions.assertEquals(5, tickets.size(), "There should be 5 tickets in the database");
    }

    @Test
    @Transactional
    public void testUpdateTicketDescription() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = Optional.ofNullable(_ticketService.findTicketById(2001));
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Update the ticket's description
        _ticketService.updateTicketDescription(existingTicket.get().getId(), "Updated Description");

        // Retrieve the updated ticket
        Optional<Ticket> updatedTicket = Optional.ofNullable(_ticketService.findTicketById(existingTicket.get().getId()));

        // Verify the ticket's description has been updated
        Assertions.assertTrue(updatedTicket.isPresent(), "Updated ticket should be retrievable");
        Assertions.assertEquals("Updated Description", updatedTicket.get().getDescription(), "Ticket description should be updated");
    }

    @Test
    @Transactional
    public void testMarkTaskAsCompleteAndCloseTicketAndSubmitReview() {
        // Retrieve an existing open ticket
        Optional<Ticket> existingTicket = Optional.ofNullable(_ticketService.findTicketById(2001));
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");
        Assertions.assertTrue(existingTicket.get().getOpen(), "Ticket with ID 2001 should be open");

        //Mark Tasks as completed
        existingTicket.get().getTasks().forEach(task -> _ticketService.markTaskAsComplete(existingTicket.get().getId(), task.getId()));
        //Make sure all the tasks are completed
        Assertions.assertTrue(existingTicket.get().getTasks().stream().allMatch(Task::getCompleted), "All tasks should be marked as completed");

        // Close the ticket
        _ticketService.closeTicket(existingTicket.get().getId());

        // Retrieve the updated ticket and verify it is closed
        Optional<Ticket> closedTicket = Optional.ofNullable(_ticketService.findTicketById(existingTicket.get().getId()));
        Assertions.assertTrue(closedTicket.isPresent(), "Closed ticket should be retrievable");
        Assertions.assertFalse(closedTicket.get().getOpen(), "Ticket should be closed");

        // Submit a review for the closed ticket
        _ticketService.submitReview(closedTicket.get().getId(), 9);

        // Retrieve the updated ticket and verify the review score
        Optional<Ticket> reviewedTicket = Optional.ofNullable(_ticketService.findTicketById(closedTicket.get().getId()));
        Assertions.assertTrue(reviewedTicket.isPresent(), "Reviewed ticket should be retrievable");
        Assertions.assertEquals(9, reviewedTicket.get().getReviewScore(), "Ticket review score should be updated");
    }

    @Test
    @Transactional
    public void testAddMessageToTicket() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Mock an existing user's ID
        int existingUserId = 10002;

        // Add a new message to the ticket
        String messageContent = "This is a new discussion message.";
        _ticketService.addMessageToTicket(existingTicket.get().getId(), existingUserId, messageContent);

        // Retrieve the updated list of discussion messages for the ticket
        List<DiscussionMessage> messages = _ticketRepo.getDiscussionMessagesByTicket(existingTicket.get().getId());

        // Verify that the new message has been added
        Assertions.assertTrue(messages.stream().anyMatch(message -> message.getContent().equals(messageContent)), "The new message should be added to the ticket");
    }

    //============== PERFORMANCE =====================
    @Test
    public void canExtractPerformanceFromTickets(){

        //Act
        var performance = _ticketService.getPerformance(10005);

        //Assert
        var expectedAverageDuration = Duration.ofDays(6);

        Assertions.assertNotNull(performance);
        Assertions.assertEquals(2,performance.solvedTickets);
        Assertions.assertEquals(6,performance.rating);
        Assertions.assertEquals(expectedAverageDuration,performance.averageTime);
    }

    @Test
    public void cannotExtractPerformanceOnEngineersWithNoClosedTickets(){

        //Act
        var performanceEmpty = _ticketService.getPerformance(10004); //Engineer 10004 has no closed tickets

        //Assert
        Assertions.assertEquals(0,performanceEmpty.solvedTickets);
        Assertions.assertEquals(0f,performanceEmpty.rating);
        Assertions.assertNull(performanceEmpty.averageTime);
    }

    //============== DELETIONS =====================
    @Test
    @Transactional
    public void canDeleteOpenTicketsOfCustomer(){

        // Customer 10003 starts with 3 closed and 1 open ticket
        var open = _ticketRepo.getOpenTicketsByCustomer(10003);
        var closed = _ticketRepo.getClosedTicketsByCustomer(10003);
        Assertions.assertEquals(1,open.size());
        Assertions.assertEquals(3,closed.size());

        // Delete ONLY the open tickets
        _ticketService.deleteOpenTicketsOfCustomer(10003);

        // Verify deletion of the one open ticket, while the closed ones remain
        open = _ticketRepo.getOpenTicketsByCustomer(10003);
        closed = _ticketRepo.getClosedTicketsByCustomer(10003);
        Assertions.assertEquals(0,open.size());
        Assertions.assertEquals(3,closed.size());
    }

    @Test
    @Transactional
    public void canUnassignOpenTicketsOfEngineer(){

        // Engineer 10005 starts with 2 closed and 1 open ticket
        var open = _ticketRepo.getOpenTicketsByEngineer(10005);
        var closed = _ticketRepo.getClosedTicketsByEngineer(10005);
        Assertions.assertEquals(1,open.size());
        Assertions.assertEquals(2,closed.size());
        Assertions.assertEquals(10005,open.get(0).getEngineerId());
        Assertions.assertEquals(10005,closed.get(0).getEngineerId());
        Assertions.assertEquals(10005,closed.get(1).getEngineerId());

        // Unassign engineer ONLY from the open ticket
        _ticketService.unassignOpenTicketsOfEngineer(10005);

        // Verify un-assignment in the one open ticket (cannot be found with 'get open tickets')
        open = _ticketRepo.getOpenTicketsByEngineer(10005);
        Assertions.assertEquals(0,open.size());

        // While the closed tickets remain unaffected
        closed = _ticketRepo.getClosedTicketsByEngineer(10005);
        Assertions.assertEquals(10005,closed.get(0).getEngineerId());
        Assertions.assertEquals(10005,closed.get(1).getEngineerId());
    }

    @Test
    public void testFindSuitableEngineer_NoAvailableEngineers() {
        // Arrange
        Integer softwareSystemId = 1;
        //Mock the userClient call and get an empty list
        Mockito.when(_userClientMock.getAvailableEngineersForSystem(softwareSystemId)).thenReturn(Collections.emptyList());

        // Act
        Integer result = _ticketService.findSuitableEngineer(softwareSystemId);

        // Assert
        assertNull(result);
    }

    @Test
    @Transactional
    public void testFindSuitableEngineer_OneAvailableEngineer() {
        // Arrange
        Integer softwareSystemId = 1;
        EngineerRepresentation engineer = new EngineerRepresentation();
        engineer.id = 1;
        Mockito.when(_userClientMock.getAvailableEngineersForSystem(softwareSystemId)).thenReturn(Collections.singletonList(engineer));

        // Act
        Integer result = _ticketService.findSuitableEngineer(softwareSystemId);

        // Assert
        Assertions.assertEquals(engineer.id, result);
    }

    @Test
    @Transactional
    public void testFindSuitableEngineer_MultipleAvailableEngineers() {
        // Arrange
        Integer softwareSystemId = 1;
        EngineerRepresentation engineer1 = new EngineerRepresentation();
        engineer1.id = 10005;
        EngineerRepresentation engineer2 = new EngineerRepresentation();
        engineer2.id = 10006;
        Mockito.when(_userClientMock.getAvailableEngineersForSystem(softwareSystemId)).thenReturn(List.of(engineer1, engineer2));

        //10006 is the one with the least tickets so we expect to get him as the most suitable engineer
        Integer result = _ticketService.findSuitableEngineer(softwareSystemId);

        // Assert
        Assertions.assertEquals(engineer2.id, result);
    }

    @Test
    void testAssignEngineer_TicketNotFound_ReturnsFalse() {
        boolean result = _ticketService.assignEngineerToTicket(999); // Non-existent ID
        Assertions.assertFalse(result);
    }

    @Test
    @Transactional
    void testAssignEngineer_ticketExists_butNoEngineerFound_returnsFalse() {
        // Given a ticket in the DB
        Ticket ticket = new Ticket();
        ticket.setCustomerId(10009);
        ticket.setDescription("one");
        ticket.setSoftwareSystemId(3001); //this software system doesnt exist
        ticket.setCreatedTime(LocalDateTime.now());
        ticket.setOpen(true);
        _ticketRepo.persist(ticket);

        // Mock the userClient call to return empty list for available engineers
        Mockito.when(_userClientMock.getAvailableEngineersForSystem(3001)).thenReturn(Collections.emptyList());

        // Assuming findSuitableEngineer returns null for 3001
        boolean result = _ticketService.assignEngineerToTicket(ticket.getId());
        Assertions.assertFalse(result);
        assertNull(ticket.getEngineerId());
    }

    @Test
    @Transactional
    void testAssignEngineer_ticketExists_getsAssigned_returnsTrue() {
        // Given a ticket in the DB
        Ticket ticket = new Ticket();
        ticket.setCustomerId(10009);
        ticket.setDescription("one");
        ticket.setSoftwareSystemId(10002); //this software system exists
        ticket.setCreatedTime(LocalDateTime.now());
        ticket.setOpen(true);
        _ticketRepo.persist(ticket);

        //Mock the userClient call to return a list with one engineer
        EngineerRepresentation engineer = new EngineerRepresentation();
        engineer.id = 10002;
        Mockito.when(_userClientMock.getAvailableEngineersForSystem(10002)).thenReturn(List.of(engineer));

        // Assuming findSuitableEngineer returns null for 10002
        boolean result = _ticketService.assignEngineerToTicket(ticket.getId());
        Assertions.assertTrue(result);
        Assertions.assertNotNull(ticket.getEngineerId());
    }
}
