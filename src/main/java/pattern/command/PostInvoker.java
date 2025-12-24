package pattern.command;

import java.util.Stack;

public class PostInvoker {
    private Stack<Command> commandStack = new Stack<>();

    public boolean executeCommand(Command command) {
        boolean result = command.execute();
        if (result) {
            commandStack.push(command);
        }
        return result;
    }

    public boolean undoLastCommand() {
        if (!commandStack.isEmpty()) {
            Command command = commandStack.pop();
            return command.undo();
        }
        return false;
    }
    
    public boolean hasCommands() {
        return !commandStack.isEmpty();
    }
}