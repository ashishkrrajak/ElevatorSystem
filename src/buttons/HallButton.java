package elevatorsystem.buttons;

import elevatorsystem.enums.Direction;

public class HallButton implements Button {
    private int floor;
    private Direction direction;
    private boolean pressed;

    public HallButton(int floor, Direction direction) {
        this.floor = floor;
        this.direction = direction;
        this.pressed = false;
    }

    @Override
    public void press() {
        this.pressed = true;
        System.out.println("Hall button pressed on floor " + floor + " for " + direction);
    }

    @Override
    public boolean isPressed() { return pressed; }

    @Override
    public void reset() { this.pressed = false; }

    public int getFloor() { return floor; }
    public Direction getDirection() { return direction; }
}
