public static void main(String[] args) {

    // Hardcoded string
    String word = "madam";

    // Create Deque
    Deque<Character> deque = new ArrayDeque<>();

    // Insert characters into deque
    for (int i = 0; i < word.length(); i++) {
        deque.addLast(word.charAt(i));
    }

    boolean isPalindrome = true;

    // Compare front and rear characters
    while (deque.size() > 1) {

        char front = deque.removeFirst();
        char rear = deque.removeLast();

        if (front != rear) {
            isPalindrome = false;
            break;
        }
    }

    // Display result
    System.out.println("Word: " + word);

    if (isPalindrome) {
        System.out.println("Result: The string is a palindrome.");
    } else {
        System.out.println("Result: The string is NOT a palindrome.");
    }

    System.out.println("Program finished.");
}