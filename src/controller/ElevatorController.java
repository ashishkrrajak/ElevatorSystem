package elevatorsystem.controller;

import elevatorsystem.models.Building;
import elevatorsystem.models.Elevator;
import elevatorsystem.models.Request;
import elevatorsystem.strategies.ElevatorSchedulingStrategy;
import elevatorsystem.strategies.LookSchedulingStrategy;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ElevatorController {
    private Building building;
    private ElevatorSchedulingStrategy strategy;
    private Queue<Request> pendingRequests;
    private ExecutorService executor;

    public ElevatorController(Building building) {
        this.building = building;
        this.strategy = new LookSchedulingStrategy();
        this.pendingRequests = new ConcurrentLinkedQueue<>();
        this.executor = Executors.newFixedThreadPool(building.getElevators().size());
    }

    public void setStrategy(ElevatorSchedulingStrategy strategy) {
        this.strategy = strategy;
    }

    public void requestElevator(int sourceFloor, int destinationFloor) {
        Request request = new Request(sourceFloor, destinationFloor);
        System.out.println("\nRequest: Floor " + sourceFloor + " -> Floor " + destinationFloor);

        Elevator selectedElevator = strategy.selectElevator(building.getElevators(), request);

        if (selectedElevator != null) {
            System.out.println("Assigned to Elevator " + selectedElevator.getId());
            selectedElevator.addStop(sourceFloor);
            selectedElevator.addStop(destinationFloor);

            executor.submit(() -> selectedElevator.move());
        } else {
            System.out.println("No available elevator. Request queued.");
            pendingRequests.add(request);
        }
    }

    public void shutdown() {
        executor.shutdown();
    }

    public void displayStatus() {
        System.out.println("\n=== Elevator System Status ===");
        for (Elevator elevator : building.getElevators()) {
            System.out.println("Elevator " + elevator.getId() +
                             ": Floor " + elevator.getCurrentFloor() +
                             " | State: " + elevator.getState() +
                             " | Direction: " + elevator.getDirection() +
                             " | Pending: " + elevator.getPendingStops());
        }
    }
}
