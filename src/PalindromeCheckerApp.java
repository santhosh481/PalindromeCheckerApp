import java.util.Stack;
import java.util.Deque;
import java.util.ArrayDeque;

public class PalindromeCheckerApp {

    public static void main(String[] args) {

        String word = "madam".repeat(100000); // Large string for timing

        // Stack strategy timing
        long startStack = System.nanoTime();
        boolean resultStack = checkPalindromeStack(word);
        long endStack = System.nanoTime();
        long timeStack = endStack - startStack;

        // Deque strategy timing
        long startDeque = System.nanoTime();
        boolean resultDeque = checkPalindromeDeque(word);
        long endDeque = System.nanoTime();
        long timeDeque = endDeque - startDeque;

        // Two-pointer char[] strategy timing
        long startTwoPointer = System.nanoTime();
        boolean resultTwoPointer = checkPalindromeTwoPointer(word);
        long endTwoPointer = System.nanoTime();
        long timeTwoPointer = endTwoPointer - startTwoPointer;

        // Display results
        System.out.println("Palindrome results:");
        System.out.println("Stack: " + resultStack + " | Time: " + timeStack + " ns");
        System.out.println("Deque: " + resultDeque + " | Time: " + timeDeque + " ns");
        System.out.println("Two-pointer: " + resultTwoPointer + " | Time: " + timeTwoPointer + " ns");
    }

    // Stack-based palindrome check
    private static boolean checkPalindromeStack(String word) {
        Stack<Character> stack = new Stack<>();
        for (char c : word.toCharArray()) stack.push(c);
        for (char c : word.toCharArray()) {
            if (c != stack.pop()) return false;
        }
        return true;
    }

    // Deque-based palindrome check
    private static boolean checkPalindromeDeque(String word) {
        Deque<Character> deque = new ArrayDeque<>();
        for (char c : word.toCharArray()) deque.addLast(c);
        while (deque.size() > 1) {
            if (deque.removeFirst() != deque.removeLast()) return false;
        }
        return true;
    }

    // Two-pointer char[] palindrome check
    private static boolean checkPalindromeTwoPointer(String word) {
        char[] chars = word.toCharArray();
        int start = 0, end = chars.length - 1;
        while (start < end) {
            if (chars[start++] != chars[end--]) return false;
        }
        return true;
    }
}