package model.model;

import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public class Classroom {
    private final String roomId;
    private int capacity;
    private String building;

    public Classroom(String roomId, int capacity, String building) {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("roomId cannot be null or blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.roomId = roomId;
        this.capacity = capacity;
        this.building = building;
    }

    public String getRoomId() { return roomId; }
    public int getCapacity() { return capacity; }
    public String getBuilding() { return building; }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    public void setBuilding(String building) { this.building = building; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Classroom)) return false;
        return roomId.equals(((Classroom) o).roomId);
    }

    @Override
    public int hashCode() { return Objects.hash(roomId); }

    @Override
    public String toString() { return roomId + " (" + building + ", capacity " + capacity + ")"; }
}
