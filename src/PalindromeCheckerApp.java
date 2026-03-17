public static void main(String[] args) {

    // Original string
    String word = "madam";

    // Create a stack to store characters
    Stack<Character> stack = new Stack<>();

    // Push each character of the string into the stack
    for (int i = 0; i < word.length(); i++) {
        stack.push(word.charAt(i));
    }

    // Variable to store reversed string
    String reversed = "";

    // Pop characters from the stack
    while (!stack.isEmpty()) {
        reversed = reversed + stack.pop();
    }

    // Display original and reversed strings
    System.out.println("Original String : " + word);
    System.out.println("Reversed String : " + reversed);

    // Check palindrome
    if (word.equals(reversed)) {
        System.out.println("Result: The string is a palindrome.");
    } else {
        System.out.println("Result: The string is NOT a palindrome.");
    }

    System.out.println("Program finished.");
}