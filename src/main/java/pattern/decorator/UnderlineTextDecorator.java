package pattern.decorator;

public class UnderlineTextDecorator extends TextDecorator {
    public UnderlineTextDecorator(TextComponent textComponent) {
        super(textComponent);
    }

    @Override
    public String getContent() {
        return "<u>" + textComponent.getContent() + "</u>";
    }
}