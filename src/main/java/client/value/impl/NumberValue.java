package client.value.impl;

import client.value.Value;

public class NumberValue extends Value<Float> {
    public float min;
    public float max;

    public NumberValue(String name, float value, float min, float max) {
        super(name, value);
        this.min = min;
        this.max = max;
    }

    public void setValue(float value) {
        if (value < min) value = min;
        if (value > max) value = max;
        super.value = value;
    }
}
