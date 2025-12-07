package pg.map_server.service;

public class MinatureProperties {
    private static final int MINIATURE_SIZE_X = 500;
    private static final int MINIATURE_SIZE_Y = 500;

    public static String get() {
        return MINIATURE_SIZE_X + " " + MINIATURE_SIZE_Y;
    }
}
