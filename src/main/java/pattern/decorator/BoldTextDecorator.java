package pattern.decorator;

public class BoldTextDecorator extends TextDecorator {
    public BoldTextDecorator(TextComponent textComponent) {
        super(textComponent);
    }

    @Override
    public String getContent() {
        return "<b>" + textComponent.getContent() + "</b>";
    }
}