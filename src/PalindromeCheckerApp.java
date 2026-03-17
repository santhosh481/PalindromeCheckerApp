
public static void main(String[] args) {

    // Hardcoded string
    String word = "madam";

    // Create Stack and Queue
    Stack<Character> stack = new Stack<>();
    Queue<Character> queue = new LinkedList<>();

    // Insert characters into both structures
    for (int i = 0; i < word.length(); i++) {
        char ch = word.charAt(i);
        stack.push(ch);      // LIFO
        queue.add(ch);       // FIFO
    }

    boolean isPalindrome = true;

    // Compare dequeue (queue) with pop (stack)
    while (!queue.isEmpty()) {

        char fromQueue = queue.remove(); // FIFO
        char fromStack = stack.pop();    // LIFO

        if (fromQueue != fromStack) {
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