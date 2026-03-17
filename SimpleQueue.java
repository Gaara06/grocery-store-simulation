//COMPLETE THIS CODE AND FIX JAVADOCS.

import java.util.AbstractQueue;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A simple queue implementation using a linked list.
 * @param <T> the type of items stored in the queue
 */
public class SimpleQueue<T> extends AbstractQueue<T> {

	/**
	 * Head node.
	 */
	protected Node<T> head;
	/**
	 * Tail node.
	 */
	protected Node<T> tail;
	/**
	 * Size of the queue.
	 */
	protected int size;

	   /**
	    * Constructor to initialize the queue.
		* Time Complexity: O(1).
	    */
    public SimpleQueue () {
		head = null;
		tail = null;
		size = 0;
    }

	/**
	 * This method inserts the specified element into this queue.
	 * @param item the item to be added
	 * @return true if it was added correctly
	 * @throws NullPointerException if item is null
	 */
	public boolean offer(T item) {
		//Time Complexity: O(1)
		//TODO: Your code here!!!

		if(item == null){
			throw new NullPointerException();
		}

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
	 * This method returns the head of this queue without removing it.
	 * @return null if the queue is empty
	 */
	public T peek() {
		//Time Complexity: O(1)
		//TODO: Your code here!!!

		if(size == 0){
			return null;
		}

		return head.item;
	}

	/**
	 * This method retrieves and removes the head of this queue.
	 * @return null if then queue is empty
	 */
	public T poll() {
		//Time Complexity: O(1)
		//TODO: Your code here!!!
		if(size == 0){
			return null;
		}
		T old = head.item;
		head = head.next;
		size--;
		return old;
	}

	/**
	 * This method returns the head of this queue without removing it.
	 * @return head's item
	 * @throws NoSuchElementException if head is null
	 */
	public T element() {
		//Time Complexity: O(1)
		//TODO: Your code here!!!
		if(head == null) throw new NoSuchElementException();
		return head.item;
	}
	
	/**
	 * This methods gives the size of the queue.
	 * @return size of queue
	 */
	public int size() {
		//Time Complexity: O(1)
		//TODO: Your code here!!!
		return size;
	}
	
	/**
	 * Iterates through the queue.
	 * @return iterator
	 */
	public Iterator<T> iterator() {
		//TODO: Your code here!!!
		return new Iterator<T>(){
			Node<T> cur = head;

			public boolean hasNext(){
				return cur != null;
			}

			public T next(){
				if(cur == null) throw new NoSuchElementException();
				T val = cur.item;
				cur = cur.next;
				return val;
			}
		};
	}
}