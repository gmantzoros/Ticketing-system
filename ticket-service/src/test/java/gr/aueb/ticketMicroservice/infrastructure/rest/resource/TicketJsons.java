package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

public class TicketJsons {

    public static String ticketJson = """
            {
                  "id": 1000,
                  "customerId": 10009,
                  "engineerId": null,
                  "softwareSystemId": 3001,
                  "createdTime": "2025-04-01T00:00:00",
                  "closedTime": null,
                  "description": "Application crashes when clicking submit button.",
                  "isOpen": true,
                  "reviewScore": null,
                  "tasks": [],
                  "discussionMessages": []
                }
        """;

    public static String ticketNullDescriptionJson = """
            {
                  "id": 1000,
                  "customerId": 10009,
                  "engineerId": null,
                  "softwareSystemId": 3001,
                  "createdTime": "2025-04-01T00:00:00",
                  "closedTime": null,
                  "description": null,
                  "isOpen": true,
                  "reviewScore": null,
                  "tasks": [],
                  "discussionMessages": []
                }
        """;

    public static String ticketNullCustomerIdJson = """
        {
              "id": 10,
              "customerId": null,
              "engineerId": null,
              "softwareSystemId": 3001,
              "createdTime": "2025-04-01T08:00:00",
              "closedTime": null,
              "description": "Ticket with null engineer ID",
              "isOpen": true,
              "reviewScore": null,
              "tasks": [],
              "discussionMessages": []
        }
        """;

    public static String ticketNullSoftwareSystemIdJson = """
        {
              "id": 10,
              "customerId": 10002,
              "engineerId": null,
              "softwareSystemId": null,
              "createdTime": "2025-04-01T08:00:00",
              "closedTime": null,
              "description": "Ticket with null engineer ID",
              "isOpen": true,
              "reviewScore": null,
              "tasks": [],
              "discussionMessages": []
        }
        """;

    public static String ticketInvalidCustomerIdJson = """
        {
              "id": 10,
              "customerId": 9999,
              "engineerId": null,
              "softwareSystemId": 10001,
              "createdTime": "2025-04-01T08:00:00",
              "closedTime": null,
              "description": "Ticket with null engineer ID",
              "isOpen": true,
              "reviewScore": null,
              "tasks": [],
              "discussionMessages": []
        }
        """;

    public static String customerServiceDownJson = """
        {
              "id": 1000,
              "customerId": 20001,
              "engineerId": null,
              "softwareSystemId": 3001,
              "createdTime": "2025-04-01T00:00:00",
              "closedTime": null,
              "description": "Application crashes when clicking submit button.",
              "isOpen": true,
              "reviewScore": null,
              "tasks": [],
              "discussionMessages": []
        }
        """;

    public static String ticketInvalidSoftSysIdJson = """
        {
              "id": 10,
              "customerId": 10001,
              "engineerId": null,
              "softwareSystemId": 9999,
              "createdTime": "2025-04-01T08:00:00",
              "closedTime": null,
              "description": "Ticket with null engineer ID",
              "isOpen": true,
              "reviewScore": null,
              "tasks": [],
              "discussionMessages": []
        }
        """;

    public static String SoftwareSystemServiceDownJson = """
        {
              "id": 1000,
              "customerId": 10002,
              "engineerId": null,
              "softwareSystemId": 20001,
              "createdTime": "2025-04-01T00:00:00",
              "closedTime": null,
              "description": "Application crashes when clicking submit button.",
              "isOpen": true,
              "reviewScore": null,
              "tasks": [],
              "discussionMessages": []
        }
        """;

}
