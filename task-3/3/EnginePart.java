public class EnginePart implements IProductPart {
    private String description;

    public EnginePart(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}
