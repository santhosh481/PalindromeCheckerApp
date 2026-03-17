// Node class for linked list
static class Node {
    char data;
    Node next;

    Node(char data) {
        this.data = data;
        this.next = null;
    }
}

// Method to check palindrome
public static boolean isPalindrome(Node head) {

    if (head == null || head.next == null) {
        return true;
    }

    Node slow = head;
    Node fast = head;

    // Find middle using fast & slow pointers
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
    }

    // Reverse second half
    Node prev = null;
    Node current = slow;

    while (current != null) {
        Node next = current.next;
        current.next = prev;
        prev = current;
        current = next;
    }

    // Compare halves
    Node firstHalf = head;
    Node secondHalf = prev;

    while (secondHalf != null) {
        if (firstHalf.data != secondHalf.data) {
            return false;
        }
        firstHalf = firstHalf.next;
        secondHalf = secondHalf.next;
    }

    return true;
}

public static void main(String[] args) {

    String word = "madam";

    // Convert string to linked list
    Node head = new Node(word.charAt(0));
    Node current = head;

    for (int i = 1; i < word.length(); i++) {
        current.next = new Node(word.charAt(i));
        current = current.next;
    }

    // Check palindrome
    boolean result = isPalindrome(head);

    System.out.println("Word: " + word);

    if (result) {
        System.out.println("Result: The string is a palindrome.");
    } else {
        System.out.println("Result: The string is NOT a palindrome.");
    }

    System.out.println("Program finished.");
}