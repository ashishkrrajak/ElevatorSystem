package elevatorsystem.models;

import elevatorsystem.enums.Direction;
import elevatorsystem.buttons.HallButton;

public class Floor {
    private int floorNumber;
    private HallButton upButton;
    private HallButton downButton;
    private Display display;

    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.upButton = new HallButton(floorNumber, Direction.UP);
        this.downButton = new HallButton(floorNumber, Direction.DOWN);
        this.display = new Display();
    }

    public void pressUpButton() { upButton.press(); }
    public void pressDownButton() { downButton.press(); }
    public int getFloorNumber() { return floorNumber; }
}
