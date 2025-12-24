package pattern.command;

public interface Command {
    boolean execute();
    boolean undo();
}