package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User{

    /**
     * Default constructor of Admin
     */
    public Admin(){}



    /**
     * Finds the most suitable engineer to assign a given ticket.
     * The suitable engineer is determined as the one with the least number of open tickets.
     *
     * @param ticket The ticket to be assigned. Must not be null and must belong to a software system.
     * @return The engineer responsible for the software system with the fewest open tickets.
     * @throws IllegalArgumentException if the ticket is null.
     * @throws IllegalArgumentException if the ticket does not have a valid software system.
     * @throws IllegalArgumentException if the software system does not have any responsible engineers.
     */
    public static Engineer findSuitableEngineer(Ticket ticket)
    {
        if(ticket==null){
            throw new IllegalArgumentException("Ticket for assignment cannot be null");
        }

        SoftwareSystem softSys =  ticket.getSoftwareSystem();
        if(softSys==null){
            throw new IllegalArgumentException("Ticket for assignment must have a software system");
        }

        Set<Engineer> responsibleEngineersSet = softSys.getResponsibleEngineers();
        if(responsibleEngineersSet.isEmpty()){
            throw new IllegalArgumentException("No engineers available for the requested system");
        }

        //Convert to list for convenience
        ArrayList<Engineer> responsibleEngineersList = new ArrayList<>(responsibleEngineersSet);

        //Sorting to find least busy
        Engineer leastBusyEngineer = responsibleEngineersList.get(0);

        for (Engineer e : responsibleEngineersList){

            if(e.getOpenTickets().size() >=  leastBusyEngineer.getOpenTickets().size()) continue;

            leastBusyEngineer = e;
        }

        return leastBusyEngineer;
    }
}