package client.command;

public abstract class Command {
    public String name;
    public String description;
    public String usage;
    
    public Command(String name, String description, String usage) {
        this.name = name;
        this.description = description;
        this.usage = usage;
    }
    
    public abstract void execute(String[] args);
}
