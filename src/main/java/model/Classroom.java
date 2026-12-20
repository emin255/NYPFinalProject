package model;

import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public class Classroom {
    private final String roomId;
    private int capacity;
    private String building;

    public Classroom(String roomId, int capacity, String building) {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("roomId boş olamaz");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity pozitif olmalı");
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
            throw new IllegalArgumentException("capacity pozitif olmalı");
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
    public String toString() { return roomId + " (" + building + ", kapasite " + capacity + ")"; }
}
