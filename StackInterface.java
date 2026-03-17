//COMPLETED - DO NOT CHANGE THIS FILE.

import java.util.EmptyStackException;

public interface StackInterface<E> {

    /**
     * Pushes an item onto the top of this stack.
     * @param item the item to be pushed onto this stack.
     * @return the item argument.
     */
    public boolean push(E item);

    /**
     * Removes the object at the top of this stack and returns that object as the value of this function.
     * 
     * @return The object at the top of this stack.
     * @throws EmptyStackException - if this stack is empty.
     */
    public E pop();

    /**
     * Looks at the object at the top of this stack without removing it from the stack.
     * @return the object at the top of this stack (the last item of the Vector object).
     * @throws EmptyStackException - if this stack is empty.
     */
    public E peek();


    /**
     * Tests if this stack is empty.
     * @return true if and only if this stack contains no items; false otherwise.
     */
    public boolean empty();

}
