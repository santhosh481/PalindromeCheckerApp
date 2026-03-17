import java.util.Stack;
import java.util.Deque;
import java.util.ArrayDeque;

public class PalindromeCheckerApp {

    public static void main(String[] args) {

        String word = "madam";

        // Choose strategy dynamically
        PalindromeStrategy strategy;

        // Example: Using Stack strategy
        strategy = new StackStrategy();

        boolean result1 = strategy.checkPalindrome(word);
        System.out.println("Using StackStrategy: " + result1);

        // Example: Using Deque strategy
        strategy = new DequeStrategy();

        boolean result2 = strategy.checkPalindrome(word);
        System.out.println("Using DequeStrategy: " + result2);
    }
}

/**
 * Strategy interface for palindrome checking
 */
interface PalindromeStrategy {
    boolean checkPalindrome(String word);
}

/**
 * Stack-based palindrome checking strategy
 */
class StackStrategy implements PalindromeStrategy {

    @Override
    public boolean checkPalindrome(String word) {

        Stack<Character> stack = new Stack<>();

        // Push characters into stack
        for (int i = 0; i < word.length(); i++) {
            stack.push(word.charAt(i));
        }

        // Pop and compare
        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) != stack.pop()) {
                return false;
            }
        }

        return true;
    }
}

/**
 * Deque-based palindrome checking strategy
 */
class DequeStrategy implements PalindromeStrategy {

    @Override
    public boolean checkPalindrome(String word) {

        Deque<Character> deque = new ArrayDeque<>();

        // Add characters to deque
        for (int i = 0; i < word.length(); i++) {
            deque.addLast(word.charAt(i));
        }

        // Compare front and rear
        while (deque.size() > 1) {
            if (deque.removeFirst() != deque.removeLast()) {
                return false;
            }
        }

        return true;
    }
}
