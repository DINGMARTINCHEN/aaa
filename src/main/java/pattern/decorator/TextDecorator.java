package pattern.decorator;

public abstract class TextDecorator implements TextComponent {
    protected TextComponent textComponent;

    public TextDecorator(TextComponent textComponent) {
        this.textComponent = textComponent;
    }

    @Override
    public void setContent(String content) {
        textComponent.setContent(content);
    }
}