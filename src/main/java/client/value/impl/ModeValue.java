package client.value.impl;

import client.value.Value;

import java.util.List;

public class ModeValue extends Value<String> {
    public List<String> modes;

    public ModeValue(String name, String mode, List<String> modes) {
        super(name, mode);
        this.modes = modes;
    }

    public void nextMode() {
        int curIndex = modes.indexOf(super.value);
        super.value = modes.get(++curIndex % modes.size());
    }
}
