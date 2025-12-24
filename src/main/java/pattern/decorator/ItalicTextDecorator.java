package pattern.decorator;

public class ItalicTextDecorator extends TextDecorator {
    public ItalicTextDecorator(TextComponent textComponent) {
        super(textComponent);
    }

    @Override
    public String getContent() {
        return "<i>" + textComponent.getContent() + "</i>";
    }
}