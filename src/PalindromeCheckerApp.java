public class PalindromeCheckerApp {

    public static void main(String[] args) {

        // Example word to check
        String word = "madam";

        // Create PalindromeChecker object
        PalindromeChecker checker = new PalindromeChecker(word);

        // Check palindrome
        boolean result = checker.checkPalindrome();

        System.out.println("Word: " + word);

        if (result) {
            System.out.println("Result: The string is a palindrome.");
        } else {
            System.out.println("Result: The string is NOT a palindrome.");
        }

        System.out.println("Program finished.");
    }
}

/**
 * Class encapsulating palindrome checking logic
 */
class PalindromeChecker {

    private String word;  // Encapsulated field

    // Constructor
    public PalindromeChecker(String word) {
        this.word = word;
    }

    /**
     * Checks whether the stored word is a palindrome
     *
     * @return true if palindrome, false otherwise
     */
    public boolean checkPalindrome() {

        // Convert to char array for efficient access
        char[] chars = word.toCharArray();

        int start = 0;
        int end = chars.length - 1;

        while (start < end) {

            if (chars[start] != chars[end]) {
                return false;
            }

            start++;
            end--;
        }

        return true;
    }
}