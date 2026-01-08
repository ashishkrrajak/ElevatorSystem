package elevatorsystem.strategies;

import elevatorsystem.models.Elevator;
import elevatorsystem.models.Request;

import java.util.List;

public interface ElevatorSchedulingStrategy {
    Elevator selectElevator(List<Elevator> elevators, Request request);
}
