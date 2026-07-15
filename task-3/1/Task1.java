public class Task1 {
    public static void main(String[] args) {
        int number = 100 + (new java.util.Random()).nextInt(900); // трёхзначное число: 100-999

        int firstDigit = number / 100;
        int secondDigit = (number / 10) % 10;
        int thirdDigit = number % 10;

        int maxDigit = Math.max(firstDigit, Math.max(secondDigit, thirdDigit));

        System.out.println("Случайное число: " + number);
        System.out.println("Наибольшая цифра: " + maxDigit);
    }
}