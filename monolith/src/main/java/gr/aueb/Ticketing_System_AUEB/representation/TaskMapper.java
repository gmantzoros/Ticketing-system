package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta")
public abstract class TaskMapper
{
    // Entity to representation
    @Mapping(source = "task.completed"   , target= "isCompleted")
    public abstract TaskRepresentation toRepresentation(Task task);

    public abstract List<TaskRepresentation> toRepresentationList(List<Task> task);

    // Representation to Entity
    @Mapping(source = "task.isCompleted"   , target= "completed")
    public abstract Task toTask(TaskRepresentation task);
    public abstract List<Task> toTaskList(List<TaskRepresentation> taskList);
}
