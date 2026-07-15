public class BodyStep implements ILineStep {
    @Override
    public IProductPart buildProductPart() {
        System.out.println("Изготовление кузова...");
        return new BodyPart("кузов седан, красный");
    }
}
