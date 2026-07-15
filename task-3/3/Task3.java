public class Task3 {
    public static void main(String[] args) {
        ILineStep bodyStep = new BodyStep();
        ILineStep chassisStep = new ChassisStep();
        ILineStep engineStep = new EngineStep();

        IAssemblyLine line = new AssemblyLine(bodyStep, chassisStep, engineStep);

        IProduct car = new Car();
        IProduct result = line.assembleProduct(car);

        System.out.println("Готовый продукт: " + result);
    }
}
