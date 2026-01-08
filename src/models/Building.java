package elevatorsystem.models;

import java.util.ArrayList;
import java.util.List;

public class Building {
    private int numFloors;
    private List<Floor> floors;
    private List<Elevator> elevators;

    public Building(int numFloors, int numElevators) {
        this.numFloors = numFloors;
        this.floors = new ArrayList<>();
        this.elevators = new ArrayList<>();

        // Initialize floors
        for (int i = 1; i <= numFloors; i++) {
            floors.add(new Floor(i));
        }

        // Initialize elevators
        for (int i = 1; i <= numElevators; i++) {
            elevators.add(new Elevator(i, 1, numFloors, 10));
        }
    }

    public List<Elevator> getElevators() { return elevators; }
    public List<Floor> getFloors() { return floors; }
    public int getNumFloors() { return numFloors; }
}
