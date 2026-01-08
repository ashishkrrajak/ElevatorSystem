package elevatorsystem.models;

import elevatorsystem.enums.DoorState;

public class Door {
    private DoorState state;

    public Door() {
        this.state = DoorState.CLOSED;
    }

    public void open() {
        if (state == DoorState.CLOSED) {
            state = DoorState.OPENING;
            System.out.println("Door opening...");
            try { Thread.sleep(500); } catch (InterruptedException e) {}
            state = DoorState.OPEN;
            System.out.println("Door open");
        }
    }

    public void close() {
        if (state == DoorState.OPEN) {
            state = DoorState.CLOSING;
            System.out.println("Door closing...");
            try { Thread.sleep(500); } catch (InterruptedException e) {}
            state = DoorState.CLOSED;
            System.out.println("Door closed");
        }
    }

    public DoorState getState() { return state; }
    public boolean isOpen() { return state == DoorState.OPEN; }
}
