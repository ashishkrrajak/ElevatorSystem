package elevatorsystem.models;

import elevatorsystem.enums.Direction;

public class Request {
    private int sourceFloor;
    private int destinationFloor;
    private Direction direction;
    private long timestamp;

    public Request(int sourceFloor, int destinationFloor) {
        this.sourceFloor = sourceFloor;
        this.destinationFloor = destinationFloor;
        this.direction = destinationFloor > sourceFloor ? Direction.UP : Direction.DOWN;
        this.timestamp = System.currentTimeMillis();
    }

    public int getSourceFloor() { return sourceFloor; }
    public int getDestinationFloor() { return destinationFloor; }
    public Direction getDirection() { return direction; }
    public long getTimestamp() { return timestamp; }
}
