package ca.maximilian.deckcraft.config;

public class ScreenCoords {
    private int x, y;

    public ScreenCoords(WidgetPosition position, int screenWidth, int screenHeight) {
        this.x = (int) (position.x() * screenWidth);
        this.y = (int) (position.y() * screenHeight);
    }

    public ScreenCoords(int x, int y, int screenWidth, int screenHeight) {
        this.x = x * screenWidth;
        this.y = y * screenHeight;
    }

    public ScreenCoords(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }
}