package elevatorsystem.models;

import elevatorsystem.enums.Direction;
import elevatorsystem.enums.ElevatorState;
import elevatorsystem.buttons.ElevatorButton;

import java.util.*;

public class Elevator {
    private int id;
    private int currentFloor;
    private Direction direction;
    private ElevatorState state;
    private Door door;
    private Display display;
    private int capacity;
    private int currentLoad;
    private TreeSet<Integer> upStops;
    private TreeSet<Integer> downStops;
    private List<ElevatorButton> buttons;
    private int minFloor;
    private int maxFloor;

    public Elevator(int id, int minFloor, int maxFloor, int capacity) {
        this.id = id;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.currentFloor = minFloor;
        this.capacity = capacity;
        this.currentLoad = 0;
        this.direction = Direction.IDLE;
        this.state = ElevatorState.IDLE;
        this.door = new Door();
        this.display = new Display();
        this.upStops = new TreeSet<>();
        this.downStops = new TreeSet<>(Collections.reverseOrder());
        this.buttons = new ArrayList<>();

        // Initialize buttons for each floor
        for (int i = minFloor; i <= maxFloor; i++) {
            buttons.add(new ElevatorButton(i));
        }
    }

    public void addStop(int floor) {
        if (floor < minFloor || floor > maxFloor) return;

        if (floor > currentFloor) {
            upStops.add(floor);
        } else if (floor < currentFloor) {
            downStops.add(floor);
        } else {
            // Same floor, open door
            openDoor();
        }
    }

    public void move() {
        if (state == ElevatorState.MAINTENANCE) return;

        while (!upStops.isEmpty() || !downStops.isEmpty()) {
            processRequests();
        }

        direction = Direction.IDLE;
        state = ElevatorState.IDLE;
        System.out.println("Elevator " + id + " is now idle at floor " + currentFloor);
    }

    private void processRequests() {
        if (direction == Direction.UP || direction == Direction.IDLE) {
            processUpRequests();
            processDownRequests();
        } else {
            processDownRequests();
            processUpRequests();
        }
    }

    private void processUpRequests() {
        while (!upStops.isEmpty()) {
            int nextFloor = upStops.pollFirst();
            moveToFloor(nextFloor);
            openDoor();
        }
    }

    private void processDownRequests() {
        while (!downStops.isEmpty()) {
            int nextFloor = downStops.pollFirst();
            moveToFloor(nextFloor);
            openDoor();
        }
    }

    private void moveToFloor(int targetFloor) {
        state = ElevatorState.MOVING;
        direction = targetFloor > currentFloor ? Direction.UP : Direction.DOWN;

        while (currentFloor != targetFloor) {
            if (direction == Direction.UP) {
                currentFloor++;
            } else {
                currentFloor--;
            }
            display.update(currentFloor, direction);
            System.out.println("Elevator " + id + " at floor " + currentFloor);

            try { Thread.sleep(300); } catch (InterruptedException e) {}
        }

        state = ElevatorState.STOPPED;
    }

    private void openDoor() {
        door.open();
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        door.close();
    }

    // Getters
    public int getId() { return id; }
    public int getCurrentFloor() { return currentFloor; }
    public Direction getDirection() { return direction; }
    public ElevatorState getState() { return state; }
    public boolean isAvailable() { return state != ElevatorState.MAINTENANCE; }
    public int getCapacity() { return capacity; }
    public int getCurrentLoad() { return currentLoad; }
    public int getPendingStops() { return upStops.size() + downStops.size(); }
}
