import java.util.ArrayList;
import java.util.List;

public class TrainConsistManagarApp {

    public static void main(String[] args) {

        // Header formatting
        System.out.println("====================================");
        System.out.println("   === Train Consist Management App ===");
        System.out.println("====================================");

        // Initialize empty consist
        List<String> trainConsist = new ArrayList<>();

        // Display initialization details
        System.out.println("\nTrain initialized successfully...");
        System.out.println("Initial Bogie Count : " + trainConsist.size());
        System.out.println("Current Train Consist : " + trainConsist);

        // System ready message
        System.out.println("\nSystem ready for operations...");
    }
}