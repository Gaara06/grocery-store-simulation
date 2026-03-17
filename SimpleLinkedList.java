//COMPLETE THIS CODE AND FIX JAVADOCS.

/**
 * Linked list that supports append, remove, get, set, insert, etc.
 * @param <T> the type of items stored in the list
 */
public class SimpleLinkedList<T> {

	   /**
	    * Head node.
	    */
    protected Node<T> head; 
	/**
	 * Tail node.
	 */
	protected Node<T> tail; 
	/**
	 * Size of the list.
	 */
	protected int size = 0;

	   /**
	    * Constructor.
	    */
    public SimpleLinkedList() {
		//Time Complexity: O(1)
		head = null;
		tail = null;
    }

	   /**
	    * This method inserts the specified element at the specified position in this list.
	    * @param index index position
	    * @param item node item
	    * @return true if it was added successfully, otherwise false
	    */
    public boolean insert(int index, T item) {
		//Time Complexity: O(N), where N is the size of the list.
		int find = 0;
		Node<T> newNode = new Node<>(item);
		Node<T> current = head;
		if(index < 0 || index > size){
			throw new IndexOutOfBoundsException("Invalid index: " + index);
		}else if(index == 0){
			newNode.next = head;
			head = newNode;	
			if(size == 0) tail = newNode;
		}else{
			while (find < index - 1){
				current = current.next;
				find++;
			}
			newNode.next = current.next;
			current.next = newNode;
			if(current == tail) tail = newNode;
		}

		size++;
		return true;
	}

	/**
	 * This method removes all the items of the list.
	 */
	public void clear() {
		//Time Complexity: O(1)
		head = null;
		tail = null;
		size = 0;
	}

	   /**
	    * This method appends the specified item to the end of this list.
	    * @param item item of the new Node
	    * @return True if it was added successfully, otherwise false
	    */
    public boolean append(T item) {
		//Time Complexity: O(1)
		if(item == null) throw new NullPointerException();
		Node<T> newNode = new Node<>(item);
		if(size == 0){
			head = newNode;
			tail = newNode;
		}else{
			tail.next = newNode;
			tail = newNode;
		}
		size++;
		return true;
	}

	   /**
	    * This method returns the item at the specified index in this list.
	    * @param index node position
	    * @return item
	    */
    public T get(int index) {
		//Time Complexity: O(N), where N is the size of the list.
		if (index < 0 || index >= size) {
			throw new IndexOutOfBoundsException("Index invalid: " + index);
		}
		Node<T> nodeWanted = head;
		int i = 0;
		while(i != index){
			nodeWanted = nodeWanted.next;
			i++;
		}
        return nodeWanted.item;
	}

	   /**
	    * This method replaces the item at the specified position in this list with the specified element.
	    * Return the old item.
	    * @param index index position
	    * @param item new item
	    * @return old value
	    */
    public T set(int index, T item) {
		//Time Complexity: O(N), where N is the size of the list.
		if(index < 0 || index >= size){
			throw new IndexOutOfBoundsException("Invalid index: " + index);
		}
		Node<T> current = head;
		T old;
		int i = 0;
		while(i != index){
			current = current.next;
			i++;
		}
		old = current.item;
		current.item = item;
        return old;
	}

	   /**
	    * This method return the size of the list.
	    * @return size
	    */
    public int size() {
		//Time Complexity: O(1)
		return size;
    }

	   /**
	    * This method removes the item at the specified index in this list.
	    * @param index node position
	    * @return the node's item removed
	    */
    public T remove(int index) {
		//Time Complexity: O(N), where N is the size of the list.
		if (index < 0 || index >= size) {
			throw new IndexOutOfBoundsException("Invalid index: " + index);
		}
		T old;
		if (index == 0) {                              // remove head
			Node<T> r = head;
			old = r.item;
			head = r.next;                              // advance head
			r.next = null;                              // detach
			if (head == null) {                         // list became empty
				tail = null;
			}
		} else {
			// walk to node just BEFORE the one to remove
			Node<T> objective = head;                   // prev
			for (int i = 0; i < index - 1; i++) {
				objective = objective.next;
			}

			Node<T> r = objective.next;                 // node to remove
			old = r.item;
			objective.next = r.next;                    // bypass r
			if (r == tail) {                            // removed last
				tail = objective;
			}
			r.next = null;                              // detach
		}

		size--;
		return old;
    }

    /**
	 * This method returns the index of the first occurrence of the specified item.
	 * Returns -1 if it's not founded.
	 * O(N).
	 * @param item item we're looking for
	 * @return the index
	 */
    public int indexOf(T item) {	
		Node<T> curr = head;
		int i = 0;
		while (curr != null) {              
			if (eq(curr.item, item)) return i;
			curr = curr.next;
			i++;
		}
		return -1;    
	}

    /**
	 * This method returns the index of the last occurrence of the specified item.
	 * Returns -1 if it's not founded.
	 * @param item item we're looking for
	 * @return the index
	 */
    public int lastIndexOf(T item) {
		   //Time Complexity: O(N), where N is the size of the list.
    	Node<T> curr = head;
    	int i = 0;
    	int last = -1;                      // track most recent match
    	while (curr != null) {
        	if (eq(curr.item, item)) last = i;
        	curr = curr.next;
        	i++;
    	}
    	return last;    
    }

	/**
	 * Helper method.
	 * Time Complexity: O(1).
	 * @param <E> the type of items stored in the list
	 * @param a first item
	 * @param b second item
	 * @return true if a equals b, false otherwise.
	 */
	private static <E> boolean eq(E a, E b) {
		return (a == null) ? (b == null) : a.equals(b);
	}
}

