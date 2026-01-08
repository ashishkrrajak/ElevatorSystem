package elevatorsystem.buttons;

public class ElevatorButton implements Button {
    private int destinationFloor;
    private boolean pressed;

    public ElevatorButton(int destinationFloor) {
        this.destinationFloor = destinationFloor;
        this.pressed = false;
    }

    @Override
    public void press() {
        this.pressed = true;
        System.out.println("Elevator button pressed for floor " + destinationFloor);
    }

    @Override
    public boolean isPressed() { return pressed; }

    @Override
    public void reset() { this.pressed = false; }

    public int getDestinationFloor() { return destinationFloor; }
}
