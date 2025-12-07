package pg.map_server.service;

public class Extent {
    private double minX;
    private double minY;
    private double maxX;
    private double maxY;

    public Extent(double minX, double maxY, double maxX, double minY) {
        this.minX = minX;
        this.minY = minY;
        this.maxX = maxX;
        this.maxY = maxY;
    }

    public String get() {
        return minX + " " + maxY + " " + maxX + " " + minY;
    }

}
