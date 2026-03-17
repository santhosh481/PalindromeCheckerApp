public static void main(String[] args) {

    // Original string with spaces and mixed case
    String text = "Madam In Eden Im Adam";

    // Normalize the string
    String normalized = text.replaceAll("\\s+", "").toLowerCase();

    boolean isPalindrome = true;

    int start = 0;
    int end = normalized.length() - 1;

    // Two-pointer comparison
    while (start < end) {

        if (normalized.charAt(start) != normalized.charAt(end)) {
            isPalindrome = false;
            break;
        }

        start++;
        end--;
    }

    // Display results
    System.out.println("Original Text  : " + text);
    System.out.println("Normalized Text: " + normalized);

    if (isPalindrome) {
        System.out.println("Result: The text is a palindrome.");
    } else {
        System.out.println("Result: The text is NOT a palindrome.");
    }

    System.out.println("Program finished.");
}