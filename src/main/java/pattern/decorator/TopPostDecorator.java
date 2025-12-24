package pattern.decorator;

public class TopPostDecorator implements PostComponent {
    private PostComponent postComponent;

    public TopPostDecorator(PostComponent postComponent) {
        this.postComponent = postComponent;
    }

    @Override
    public String getDisplayTitle() {
        return "[置顶] " + postComponent.getDisplayTitle();
    }
}
