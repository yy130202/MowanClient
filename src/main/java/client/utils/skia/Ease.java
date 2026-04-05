package client.utils.skia;

public class Ease {
    public float current;
    public float target;
    public float speed = 0.1f;

    public void update() {
        float delta = target - current;
        current += delta * speed;
    }
}