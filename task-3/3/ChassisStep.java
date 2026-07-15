public class ChassisStep implements ILineStep {
    @Override
    public IProductPart buildProductPart() {
        System.out.println("Изготовление шасси...");
        return new ChassisPart("шасси усиленное 4x4");
    }
}
