package elevatorsystem;

import elevatorsystem.controller.ElevatorController;
import elevatorsystem.models.Building;
import elevatorsystem.strategies.NearestElevatorStrategy;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // Create a building with 10 floors and 3 elevators
        Building building = new Building(10, 3);
        ElevatorController controller = new ElevatorController(building);

        // Display initial status
        controller.displayStatus();

        // Simulate requests
        controller.requestElevator(1, 5);
        Thread.sleep(500);

        controller.requestElevator(3, 7);
        Thread.sleep(500);

        controller.requestElevator(8, 2);
        Thread.sleep(500);

        // Wait for elevators to complete
        Thread.sleep(5000);

        controller.displayStatus();

        // Change scheduling strategy
        controller.setStrategy(new NearestElevatorStrategy());
        controller.requestElevator(4, 9);

        Thread.sleep(5000);
        controller.displayStatus();

        controller.shutdown();
    }
}
