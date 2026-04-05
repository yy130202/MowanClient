package client.value;

public abstract class Value<Type> {
    public String name;
    public Type value;

    public Value(String name, Type value) {
        this.name = name;
        this.value = value;
    }
}