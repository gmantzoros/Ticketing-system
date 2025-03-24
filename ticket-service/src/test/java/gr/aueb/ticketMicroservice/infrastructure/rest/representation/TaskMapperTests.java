package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import gr.aueb.ticketMicroservice.domain.Task;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;

public class TaskMapperTests {
    private Task _task;
    private TaskRepresentation _taskRepr;

    @BeforeEach
    public void setup(){
        _task = new Task("Check logs",false);
        _task.setId(5);

        _taskRepr= new TaskRepresentation();
        _taskRepr.description = "Contact the admin";
        _taskRepr.isCompleted = true;
    }

    @Test
    public void canMapTask(){
        //Act
        var taskRepr = Mappers.getMapper(TaskMapper.class).toRepresentation(_task);

        //Assert
        Assertions.assertNotNull(taskRepr);
        Assertions.assertEquals(_task.getId()         ,taskRepr.id);
        Assertions.assertEquals(_task.getCompleted()  ,taskRepr.isCompleted);
        Assertions.assertEquals(_task.getDescription(),taskRepr.description);
    }

    @Test
    public void canMapTaskList(){
        //Arrange
        var taskList = new ArrayList<Task>();
        taskList.add(_task);
        taskList.add(_task);

        //Act
        var taskReprList = Mappers.getMapper(TaskMapper.class).toRepresentationList(taskList);

        //Assert
        Assertions.assertNotNull(taskReprList);
        Assertions.assertEquals(2,taskReprList.size());

        var taskRepr = taskReprList.get(1);
        Assertions.assertNotNull(taskRepr);
        Assertions.assertEquals(_task.getId()         ,taskRepr.id);
        Assertions.assertEquals(_task.getCompleted()  ,taskRepr.isCompleted);
        Assertions.assertEquals(_task.getDescription(),taskRepr.description);
    }

    @Test
    public void canMapTaskRepresentation(){
        //Act
        var task = Mappers.getMapper(TaskMapper.class).toTask(_taskRepr);

        //Assert
        Assertions.assertNotNull(task);
        Assertions.assertEquals(_taskRepr.id,task.getId());
        Assertions.assertEquals(_taskRepr.isCompleted, task.getCompleted());
        Assertions.assertEquals(_taskRepr.description, task.getDescription());
    }

    @Test
    public void canMapTaskListRepresentation(){
        //Arrange
        var taskReprList = new ArrayList<TaskRepresentation>();
        taskReprList.add(_taskRepr);
        taskReprList.add(_taskRepr);

        //Act
        var taskList = Mappers.getMapper(TaskMapper.class).toTaskList(taskReprList);

        //Assert
        Assertions.assertNotNull(taskList);
        Assertions.assertEquals(2,taskList.size());

        var task2 = taskList.get(1);
        Assertions.assertNotNull(task2);
        Assertions.assertEquals(_taskRepr.id,task2.getId());
        Assertions.assertEquals(_taskRepr.isCompleted, task2.getCompleted());
        Assertions.assertEquals(_taskRepr.description, task2.getDescription());
    }
}
