public class ParkingSpot {
// parking spot class
    private String spotID;
    private String size;
    private boolean available;

    public ParkingSpot(String spotID, String size) {
        this.spotID = spotID;
        this.size = size;
        this.available = true;
    }

    public String getSpotID() {
        return spotID;
    }

    public String getSize() {
        return size;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
