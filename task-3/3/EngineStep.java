public class EngineStep implements ILineStep {
    @Override
    public IProductPart buildProductPart() {
        System.out.println("Изготовление двигателя...");
        return new EnginePart("двигатель V6, 250 л.с.");
    }
}
