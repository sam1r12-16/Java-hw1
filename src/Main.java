import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

class IntegralCalculator {
    public double calcFunc(double x) {
        if (x <= 0) return 0;

        double firstVal = Math.pow(x, 5) / (Math.pow(x, 2) + 1);
        double secondVal = Math.log(Math.sqrt(x));
        double base = firstVal + secondVal;

        if (base < 0) return 0;

        double logResult = x * Math.log(base);
        if (logResult > 700) return Double.MAX_VALUE;

        return Math.pow(base, x);
    }
}

class SlowIntegral extends IntegralCalculator {
    public void calcSquare() {
        int startTime = (int)(System.nanoTime() / 1000);
        int max_point = 1_000_000;
        int sizeX = 100;
        int sizeY = 10;

        Random rand = new Random();
        int pointsUnderCurve = 0;

        for (int i = 0; i < max_point; i++) {
            double newX = rand.nextDouble() * sizeX;
            double newY = rand.nextDouble() * sizeY;
            if(calcFunc(newX) >= newY) pointsUnderCurve++;
        }

        double area = ((double)pointsUnderCurve / max_point) * sizeX * sizeY;
        int endTime = (int)(System.nanoTime() / 1000);

        System.out.println("Площадь интеграла: " + area);
        System.out.println("Время выполнения программы без многопоточки: " + (endTime - startTime));
    }
}

class MyThread extends Thread {
    private AtomicInteger totalPoints;
    private int max_point = 200_000;
    private int sizeX = 100;
    private int sizeY = 10;
    Random rand = new Random();
    private IntegralCalculator calculator;

    public MyThread(AtomicInteger totalPoints) {
        this.totalPoints = totalPoints;
        this.calculator = new IntegralCalculator();
    }

    @Override
    public void run() {
        int localPoints = 0;
        for (int i = 0; i < max_point; i++) {
            double newX = rand.nextDouble() * sizeX;
            double newY = rand.nextDouble() * sizeY;
            if(calculator.calcFunc(newX) >= newY) localPoints++;
        }
        totalPoints.addAndGet(localPoints);
    }
}

class FastIntegralCalc extends IntegralCalculator {
    private int startCalcTime = 0;
    private int endCalcTime = 0;
    private int max_point = 1_000_000;
    private int sizeX = 100;
    private int sizeY = 10;

    public void calcSquare() {
        startCalcTime = (int)(System.nanoTime() / 1000);
        MyThread[] threads = new MyThread[5];
        AtomicInteger totalPoints = new AtomicInteger(0);

        for (int i = 0; i < 5; i++) {
            threads[i] = new MyThread(totalPoints);
            threads[i].start();
        }

        try {
            for (MyThread thread : threads) {
                thread.join();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        int current_point = totalPoints.get();
        double area = ((double)current_point / max_point) * sizeX * sizeY;
        System.out.println("Площадь интеграла: " + area);
        endCalcTime = (int)(System.nanoTime() / 1000);
        System.out.println("Время выполнения программы c многопоточкой: " + (endCalcTime - startCalcTime));
    }
}

public class Main {
    public static void main(String[] args) {
        SlowIntegral slowCalc = new SlowIntegral();
        slowCalc.calcSquare();

        System.out.println();

        FastIntegralCalc fastCalc = new FastIntegralCalc();
        fastCalc.calcSquare();
    }
}