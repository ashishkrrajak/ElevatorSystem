# Elevator System - Low Level Design

## Table of Contents
1. [Problem Statement](#problem-statement)
2. [Requirements](#requirements)
3. [Design Patterns Used](#design-patterns-used)
4. [Class Design](#class-design)
5. [Scheduling Algorithms](#scheduling-algorithms)
6. [State Machine Design](#state-machine-design)
7. [Code Walkthrough](#code-walkthrough)
8. [Extensibility](#extensibility)

---

## Problem Statement

Design an Elevator System for a multi-floor building that:
- Manages multiple elevators
- Handles requests from different floors
- Optimizes elevator movement for efficiency
- Displays current floor and direction

---

## Requirements

### Functional Requirements
1. Building has multiple floors and multiple elevators
2. Each floor has up/down call buttons
3. Each elevator has floor buttons inside
4. System dispatches the most appropriate elevator
5. Elevators move up/down and stop at requested floors
6. Doors open/close automatically

### Non-Functional Requirements
1. Minimize average waiting time
2. Efficient scheduling algorithm
3. Handle concurrent requests
4. System should be extensible for new algorithms

---

## Design Patterns Used

### 1. Strategy Pattern
**Used in:** Elevator Scheduling

**Why:** Different buildings may need different scheduling algorithms. Strategy pattern allows:
- Runtime algorithm switching
- Easy addition of new algorithms
- Clean separation of concerns

```java
interface ElevatorSchedulingStrategy {
    Elevator selectElevator(List<Elevator> elevators, Request request);
}
```

### 2. State Pattern (Implicit)
**Used in:** Elevator State Management

**Why:** Elevator behavior changes based on its state (IDLE, MOVING, STOPPED).

### 3. Observer Pattern (Potential)
**Used for:** Notifying displays and controllers of state changes

### 4. Command Pattern
**Used in:** Request handling

**Why:** Encapsulates elevator requests as objects for queuing and processing.

---

## Class Design

### Core Components

| Class | Responsibility |
|-------|---------------|
| `Elevator` | Manages single elevator state and movement |
| `Floor` | Represents a floor with hall buttons |
| `Building` | Container for floors and elevators |
| `ElevatorController` | Central request dispatcher |
| `Request` | Encapsulates floor request |

### Supporting Components

| Class | Responsibility |
|-------|---------------|
| `Door` | Manages door operations |
| `Display` | Shows current floor and direction |
| `HallButton` | Floor call button |
| `ElevatorButton` | In-elevator floor button |

---

## Scheduling Algorithms

### 1. LOOK Algorithm (Default)
Also known as "Elevator Algorithm" - similar to SCAN but doesn't go to extremes.

```java
class LookSchedulingStrategy implements ElevatorSchedulingStrategy {
    private int calculateScore(Elevator elevator, Request request) {
        int distance = Math.abs(elevator.getCurrentFloor() - request.getSourceFloor());

        // Prefer elevator going in the same direction
        if (elevator.getDirection() == request.getDirection()) {
            if (canPickupOnWay(elevator, request)) {
                return distance; // Best score
            }
        }

        // Idle elevators are second choice
        if (elevator.getDirection() == Direction.IDLE) {
            return distance + 1;
        }

        // Elevator going opposite direction - highest cost
        return distance + 10;
    }
}
```

**Pros:**
- Efficient for high-traffic buildings
- Reduces direction changes
- Fair service distribution

**Cons:**
- May not minimize individual wait times
- More complex implementation

### 2. Nearest Elevator Strategy
Simply picks the closest available elevator.

```java
class NearestElevatorStrategy implements ElevatorSchedulingStrategy {
    public Elevator selectElevator(List<Elevator> elevators, Request request) {
        Elevator nearest = null;
        int minDistance = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            int distance = Math.abs(elevator.getCurrentFloor() - request.getSourceFloor());
            if (distance < minDistance) {
                minDistance = distance;
                nearest = elevator;
            }
        }
        return nearest;
    }
}
```

**Pros:**
- Simple to implement
- Quick response for light traffic

**Cons:**
- Inefficient for heavy traffic
- May cause elevator bunching

### 3. Zone-Based Strategy (Extension)
Assigns elevators to specific floor zones.

---

## State Machine Design

### Elevator States

```
┌─────────────────────────────────────────────────────┐
│                                                     │
│  ┌──────┐  request   ┌────────┐  arrived  ┌──────┐ │
│  │ IDLE │ ─────────> │ MOVING │ ────────> │STOPPED│ │
│  └──────┘            └────────┘           └──────┘ │
│      ^                   │                   │     │
│      │                   │                   │     │
│      │  no more stops    │    more stops     │     │
│      └───────────────────┴───────────────────┘     │
│                                                     │
└─────────────────────────────────────────────────────┘
```

### Door States

```
┌─────────────────────────────────────────────────┐
│                                                 │
│  ┌────────┐  open()  ┌─────────┐  done  ┌────┐ │
│  │ CLOSED │ ───────> │ OPENING │ ─────> │OPEN│ │
│  └────────┘          └─────────┘        └────┘ │
│      ^                                    │    │
│      │                                    │    │
│      │  done      ┌─────────┐   close()   │    │
│      └────────────│ CLOSING │<────────────┘    │
│                   └─────────┘                  │
│                                                 │
└─────────────────────────────────────────────────┘
```

---

## Code Walkthrough

### 1. Request Processing Flow

```java
public void requestElevator(int sourceFloor, int destinationFloor) {
    // 1. Create request
    Request request = new Request(sourceFloor, destinationFloor);

    // 2. Select best elevator using strategy
    Elevator selectedElevator = strategy.selectElevator(
        building.getElevators(), request
    );

    // 3. Add stops to elevator
    if (selectedElevator != null) {
        selectedElevator.addStop(sourceFloor);
        selectedElevator.addStop(destinationFloor);

        // 4. Start elevator movement (async)
        executor.submit(() -> selectedElevator.move());
    }
}
```

### 2. Elevator Movement

```java
public void move() {
    while (!upStops.isEmpty() || !downStops.isEmpty()) {
        if (direction == Direction.UP || direction == Direction.IDLE) {
            processUpRequests();  // Complete all up requests first
            processDownRequests(); // Then down requests
        } else {
            processDownRequests();
            processUpRequests();
        }
    }
    direction = Direction.IDLE;
    state = ElevatorState.IDLE;
}
```

### 3. Stop Management with TreeSet

```java
// Up stops sorted in ascending order
private TreeSet<Integer> upStops = new TreeSet<>();

// Down stops sorted in descending order
private TreeSet<Integer> downStops = new TreeSet<>(Collections.reverseOrder());

public void addStop(int floor) {
    if (floor > currentFloor) {
        upStops.add(floor);
    } else if (floor < currentFloor) {
        downStops.add(floor);
    }
}
```

---

## Key Design Decisions

### 1. Separate Up/Down Stop Collections
- TreeSet maintains sorted order
- O(log n) insertion and removal
- Natural ordering for LOOK algorithm

### 2. Asynchronous Movement
- Each elevator runs in its own thread
- Controller can handle multiple requests
- Non-blocking request handling

### 3. Strategy Pattern for Scheduling
- Easy to swap algorithms
- No modification to existing code
- Configurable at runtime

### 4. Centralized Controller
- Single point for request handling
- Easier to implement complex logic
- Simpler state management

---

## Extensibility

### Adding Priority Requests
```java
class PriorityRequest extends Request {
    private int priority; // 1 = VIP, 2 = Normal

    // VIP elevators, emergency mode
}
```

### Adding Maintenance Mode
```java
public void setMaintenanceMode(boolean maintenance) {
    this.state = maintenance ? ElevatorState.MAINTENANCE : ElevatorState.IDLE;
}
```

### Adding Weight Sensors
```java
class Elevator {
    private int maxWeight;
    private int currentWeight;

    public boolean canAddPassenger(int weight) {
        return currentWeight + weight <= maxWeight;
    }
}
```

### Adding Emergency Mode
```java
interface EmergencyProtocol {
    void activateFireMode(); // All elevators to ground
    void activateEarthquakeMode(); // Stop at nearest floor
}
```

---

## Time and Space Complexity

| Operation | Time Complexity | Space Complexity |
|-----------|----------------|------------------|
| Add Stop | O(log n) | O(1) |
| Select Elevator | O(e) | O(1) |
| Move to Floor | O(f) | O(1) |
| Process All Stops | O(s log s) | O(s) |

Where e = elevators, f = floors, s = stops, n = total stops

---

## Interview Tips

1. **Clarify Requirements**
   - Number of elevators?
   - Building type (office, residential)?
   - Peak traffic patterns?

2. **Start Simple**
   - Single elevator first
   - Basic up/down movement
   - Then add scheduling

3. **Discuss Trade-offs**
   - LOOK vs FCFS algorithms
   - Centralized vs distributed control
   - Synchronous vs async processing

4. **Consider Edge Cases**
   - All elevators busy
   - Elevator at capacity
   - Maintenance mode

---

## Real-World Considerations

1. **Peak Hour Handling**
   - Morning: Many go up from lobby
   - Evening: Many go down to lobby
   - Zone-based allocation

2. **Energy Efficiency**
   - Minimize empty trips
   - Regenerative braking
   - Sleep mode for idle elevators

3. **Safety Features**
   - Door sensors
   - Overload detection
   - Emergency communication

---

## References
- Elevator Algorithm (LOOK) - Operating Systems concepts
- Real-time Systems Design
- Building Automation Systems

