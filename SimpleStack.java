//COMPLETE THIS CODE AND FIX JAVADOCS.
//Your solution MUST use SimpleLinkedList class.

/**
 * Stack class.
 * @param <E> the type of items stored in the stack
 */
public class SimpleStack<E> implements StackInterface<E> {

    /**
     * List to store stack items.
     * @param <E> the type of items stored in the stack
     */
    private final SimpleLinkedList<E> list;

    /**
     * Constructor to initialize the stack.
     */
    public SimpleStack () {
        //Time Complexity: O(1)
        list  = new SimpleLinkedList<>();
    }

    /**
     * Pushes an item onto the top of this stack.
     * @param item the item to be pushed onto this stack.
     * @return true if the item is pushed, false otherwise.
     */
    @Override
    public boolean push(E item) {
        //Time Complexity: O(1)
        //TODO: Your code here!!!
        list.append(item);
        return true;
        
    }

    /**
     * Removes the object at the top of this stack and returns that
     * object as the value of this function.
     * @return The object at the top of this stack (the last item of the list).
     */
    @Override
    public E pop() {
        //Time Complexity: O(1)
        //TODO: Your code here!!!
        return list.remove(size()- 1);
    }

    /**
     * Looks at the object at the top of this stack without removing it
     * from the stack.
     * @return the object at the top of this stack (the last item of the list).
     */
    @Override
    public E peek() {
        //Time Complexity: O(1)
        //TODO: Your code here!!!

        return list.get(size() - 1);
    }

    /**
     * Tests if this stack is empty.
     * @return true if and only if this stack contains no items; false otherwise.
     */
    @Override
    public boolean empty() {
        //Time Complexity: O(1)
        //TODO: Your code here!!! 
        if(size() == 0) {
            return true;
        }else{ 
            return false;
        }
    }

    /**
     * Returns the number of items in this stack.
     * @return the number of items in this stack.
     */
    public int size() {
        //Time Complexity: O(1)
        //TODO: Your code here!!!
        
        return list.size();
    }
    
}
