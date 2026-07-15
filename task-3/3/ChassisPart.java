public class ChassisPart implements IProductPart {
    private String description;

    public ChassisPart(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}
