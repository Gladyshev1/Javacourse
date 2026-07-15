public class BodyPart implements IProductPart {
    private String description;

    public BodyPart(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}
