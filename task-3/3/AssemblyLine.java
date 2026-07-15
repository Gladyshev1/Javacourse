public class AssemblyLine implements IAssemblyLine {
    private ILineStep firstStep;
    private ILineStep secondStep;
    private ILineStep thirdStep;

    public AssemblyLine(ILineStep firstStep, ILineStep secondStep, ILineStep thirdStep) {
        this.firstStep = firstStep;
        this.secondStep = secondStep;
        this.thirdStep = thirdStep;
    }

    @Override
    public IProduct assembleProduct(IProduct product) {
        System.out.println("Начало сборки продукта ");

        IProductPart firstPart = firstStep.buildProductPart();
        product.installFirstPart(firstPart);

        IProductPart secondPart = secondStep.buildProductPart();
        product.installSecondPart(secondPart);

        IProductPart thirdPart = thirdStep.buildProductPart();
        product.installThirdPart(thirdPart);

        System.out.println("Сборка завершена ");
        return product;
    }
}
