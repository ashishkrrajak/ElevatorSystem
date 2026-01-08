package elevatorsystem.strategies;

import elevatorsystem.enums.Direction;
import elevatorsystem.models.Elevator;
import elevatorsystem.models.Request;

import java.util.List;

public class LookSchedulingStrategy implements ElevatorSchedulingStrategy {
    @Override
    public Elevator selectElevator(List<Elevator> elevators, Request request) {
        Elevator bestElevator = null;
        int minScore = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            if (!elevator.isAvailable()) continue;

            int score = calculateScore(elevator, request);
            if (score < minScore) {
                minScore = score;
                bestElevator = elevator;
            }
        }

        return bestElevator;
    }

    private int calculateScore(Elevator elevator, Request request) {
        int distance = Math.abs(elevator.getCurrentFloor() - request.getSourceFloor());

        // Prefer elevator going in the same direction
        if (elevator.getDirection() == request.getDirection()) {
            if (elevator.getDirection() == Direction.UP &&
                elevator.getCurrentFloor() <= request.getSourceFloor()) {
                return distance;
            } else if (elevator.getDirection() == Direction.DOWN &&
                       elevator.getCurrentFloor() >= request.getSourceFloor()) {
                return distance;
            }
        }

        // Idle elevators are second choice
        if (elevator.getDirection() == Direction.IDLE) {
            return distance + 1;
        }

        // Elevator going opposite direction
        return distance + 10;
    }
}
