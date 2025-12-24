package pattern.decorator;

public class ColorTextDecorator extends TextDecorator {
    private String color;

    public ColorTextDecorator(TextComponent textComponent, String color) {
        super(textComponent);
        this.color = color;
    }

    @Override
    public String getContent() {
        return "<span style='color:" + color + "'>" + textComponent.getContent() + "</span>";
    }
}