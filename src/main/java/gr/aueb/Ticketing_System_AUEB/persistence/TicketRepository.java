package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.RequestScoped;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequestScoped
public class TicketRepository implements PanacheRepositoryBase<Ticket, Integer> {

    public List<Ticket> getTickets() {

        return find("Select t from Ticket t").list();
    }

    public Optional<Ticket> findTicketById(Integer id) {
        return findByIdOptional(id);
    }

    public void updateTicketDescription(Integer id, String description) {
        findTicketById(id).ifPresent(ticket -> {
            ticket.setDescription(description);
            persist(ticket);
        });
    }

    public List<Ticket> getOpenTicketsByCustomer(Integer customerId) {
        return find("Select t from Ticket t where t.customer.id = ?1 and t.isOpen = true", customerId).list();
    }

    public List<Ticket> getClosedTicketsByCustomer(Integer customerId) {
        return find("Select t from Ticket t where t.customer.id = ?1 and t.isOpen = false", customerId).list();
    }

    public List<Ticket> getOpenTicketsByEngineer(Integer engineerId) {
        return find("Select t from Ticket t where t.engineer.id = ?1 and t.isOpen = true", engineerId).list();
    }

    public List<Ticket> getClosedTicketsByEngineer(Integer engineerId) {
        return find("Select t from Ticket t where t.engineer.id = ?1 and t.isOpen = false", engineerId).list();
    }

    public void submitReview(Integer ticketId, int rating) {
    findTicketById(ticketId).ifPresent(ticket -> {
        if (!ticket.getOpen()) {
            ticket.setReviewScore(rating);
            persist(ticket);
        }
    });
    }

    public void addMessageToTicket(Integer ticketId, User user, String messageContent) {
    findTicketById(ticketId).ifPresent(ticket -> {
        DiscussionMessage message = new DiscussionMessage();
        message.setTicket(ticket);
        message.setUser(user);
        message.setContent(messageContent);
        message.setSentTime(LocalDateTime.now());
        ticket.addDiscussionMessage(message);
        persist(ticket);
    });
    }

    public List<DiscussionMessage> getDiscussionMessagesByTicket(Integer ticketId) {
        return getEntityManager()
                .createQuery("Select dm from DiscussionMessage dm where dm.ticket.id = :ticketId", DiscussionMessage.class)
                .setParameter("ticketId", ticketId)
                .getResultList();
    }

    public List<Task> getTasksByTicket(Integer ticketId) {
        return getEntityManager()
                .createQuery("Select t from Task t where t.ticket.id = :ticketId", Task.class)
                .setParameter("ticketId", ticketId)
                .getResultList();
    }

    public void addTaskToTicket(Integer ticketId, Task task, Integer prerequisiteTaskId) {
        findTicketById(ticketId).ifPresent(ticket -> {
            if (prerequisiteTaskId != null) {
                Optional<Task> prerequisiteTask = getEntityManager()
                        .createQuery("Select t from Task t where t.id = :prerequisiteTaskId", Task.class)
                        .setParameter("prerequisiteTaskId", prerequisiteTaskId)
                        .getResultStream()
                        .findFirst();
                prerequisiteTask.ifPresent(task::addPrerequisiteTask);
            }
            task.setTicket(ticket);
            ticket.getTasks().add(task);
            persist(ticket);
        });
    }

    public void markTaskAsComplete(Integer ticketId, Integer taskId) {
        findTicketById(ticketId).ifPresent(ticket -> {
            Optional<Task> taskOptional = ticket.getTasks().stream()
                    .filter(task -> task.getId().equals(taskId))
                    .findFirst();

            if (taskOptional.isPresent()) {
                Task task = taskOptional.get();
                if (task.canCompleteTask()) {
                    task.setCompleted(true);
                    persist(ticket);
                } else {
                    throw new IllegalStateException("Prerequisite tasks are not completed");
                }
            } else {
                throw new IllegalArgumentException("Task not found");
            }
        });
    }

    public void closeTicket(Integer ticketId) {
        findTicketById(ticketId).ifPresent(ticket -> {
            if (ticket.canCloseTicket()){
                ticket.setClosedTime(LocalDateTime.now());
                ticket.setOpen(false);
                persist(ticket);
            } else {
                throw new IllegalStateException("All tasks must be completed before closing the ticket");
            }
        });
    }

    public void deleteTicketById(Integer ticketId) {
        //First Tasks regarding this Ticket must be deleted
        getTasksByTicket(ticketId).forEach(task -> getEntityManager().remove(task));
        //Second DMs regarding this Ticket must be deleted
        getDiscussionMessagesByTicket(ticketId).forEach(discussionMessage -> getEntityManager().remove(discussionMessage));
        // Check if the ticket exists, if not throw an exception
        findTicketById(ticketId).ifPresentOrElse(this::delete, () -> {
            throw new IllegalArgumentException("Ticket not found");
        });
    }

    public Performance getPerformance(int engId){

        // Get all the CLOSED tickets concerning a specific engineer
        // Checking of whether this engID exists, will occur at a different place
        var closedTicketList = find("SELECT t FROM Ticket t WHERE t.engineer.id = ?1 AND t.isOpen = ?2",engId,false).list();

        //Extract the performance metrics
        var solvedTicketNum = closedTicketList.size();

        if(solvedTicketNum==0) return null; //There is no performance with 0 closed tickets

        Duration sumDuration = Duration.ZERO;
        float sumRating = 0f;

        for (Ticket t: closedTicketList ){
            //get ticketDuration
            Duration ticketDuration = Duration.between(t.getCreatedTime(), t.getClosedTime());
            //add it to the total
            sumDuration = sumDuration.plus(ticketDuration);
            //get ticket rating
            sumRating += t.getReviewScore();
        }
        Duration averageDuration = sumDuration.dividedBy(solvedTicketNum);
        float averageRating = sumRating/solvedTicketNum;

        //Create Performance object

        return new Performance(averageRating, averageDuration, solvedTicketNum);
    }
    public void unassignSystemFromTickets(Integer systemId) {
        var query = getEntityManager()
                .createQuery("UPDATE Ticket t SET t.softwareSystem = null WHERE t.softwareSystem.id = :systemId")
                .setParameter("systemId", systemId);
        query.executeUpdate();
    }
    
    public void deleteMessagesByUserId(int userId) {
        var query = getEntityManager()
                .createQuery("DELETE FROM DiscussionMessage dm WHERE dm.user.id = :userId")
                .setParameter("userId", userId);
        query.executeUpdate();
    }
    public void unassignCustomerFromTickets(int customerId) {
        var query = getEntityManager()
                .createQuery("UPDATE Ticket t SET t.customer = null WHERE t.customer.id = :userId")
                .setParameter("userId", customerId);
        query.executeUpdate();
    }
    public void unassignEngineerFromTickets(int engineerId) {
        var query = getEntityManager()
                .createQuery("UPDATE Ticket t SET t.engineer = null WHERE t.engineer.id = :userId")
                .setParameter("userId", engineerId);
        query.executeUpdate();
    }
}



