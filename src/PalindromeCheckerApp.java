public static boolean isPalindrome(String str, int start, int end) {

    // Base condition
    if (start >= end) {
        return true;
    }

    // Compare characters
    if (str.charAt(start) != str.charAt(end)) {
        return false;
    }

    // Recursive call
    return isPalindrome(str, start + 1, end - 1);
}

public static void main(String[] args) {

    // Hardcoded string
    String word = "madam";

    // Call recursive method
    boolean result = isPalindrome(word, 0, word.length() - 1);

    System.out.println("Word: " + word);

    if (result) {
        System.out.println("Result: The string is a palindrome.");
    } else {
        System.out.println("Result: The string is NOT a palindrome.");
    }

    System.out.println("Program finished.");
}