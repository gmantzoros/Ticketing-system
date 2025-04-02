package gr.aueb.ticketMicroservice.infrastructure.persistence;

import gr.aueb.ticketMicroservice.domain.DiscussionMessage;
import gr.aueb.ticketMicroservice.domain.Task;
import gr.aueb.ticketMicroservice.domain.Ticket;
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

    public List<Ticket> getOpenTicketsByCustomer(Integer customerId) {
        return find("Select t from Ticket t where t.customerId = ?1 and t.isOpen = true", customerId).list();
    }

    public List<Ticket> getClosedTicketsByCustomer(Integer customerId) {
        return find("Select t from Ticket t where t.customerId = ?1 and t.isOpen = false", customerId).list();
    }

    public List<Ticket> getOpenTicketsByEngineer(Integer engineerId) {
        return find("Select t from Ticket t where t.engineerId = ?1 and t.isOpen = true", engineerId).list();
    }

    public List<Ticket> getClosedTicketsByEngineer(Integer engineerId) {
        return find("Select t from Ticket t where t.engineerId = ?1 and t.isOpen = false", engineerId).list();
    }

    //Todo: mby move to service tier
    public void addMessageToTicket(Integer ticketId, Integer user_id, String messageContent) {
    findTicketById(ticketId).ifPresent(ticket -> {
        DiscussionMessage message = new DiscussionMessage();
        message.setTicket(ticket);
        message.setUserId(user_id);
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

    //Todo: maybe move to service tier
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

    //TODO: Move to service tier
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

}



