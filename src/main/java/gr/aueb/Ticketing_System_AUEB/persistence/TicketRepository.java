package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.DiscussionMessage;
import gr.aueb.Ticketing_System_AUEB.domain.Task;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import gr.aueb.Ticketing_System_AUEB.domain.User;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.RequestScoped;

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
        findTicketById(ticketId).ifPresentOrElse(this::delete, () -> {
            throw new IllegalArgumentException("Ticket not found");
        });
    }
}



