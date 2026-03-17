//COMPLETE THIS CODE AND FIX JAVADOCS.
// You MUST use it anywhere you need to use a Node in your code.

/**
 * Class that creates a Node.
 * @param <T> the type of items stored in the node
 */
class Node<T> {
	/**
	 * Item of the node.
	 */
	protected T item;
	/**
	 * Pointer to the next node.
	 */
	protected Node<T> next = null;
    
	/**
	 * Method to set the item with the given value.
	 * @param item items to store
	 */
	public Node(T item ) {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		this.item = item;
	}

	/**
	 * Method to set the item and next node.
	 * @param item items
	 * @param next next node
	 */
	public Node(T item, Node<T> next) {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		this.item = item;
		this.next = next;
	}
}