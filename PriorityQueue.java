//COMPLETE THIS CODE AND FIX JAVADOCS.

import java.util.NoSuchElementException;

/**
 * A priority queue implemented as a sorted linked list.
 * The item with the highest priority (lowest value) is at the front of the queue.
 * @param <T> the type of items stored in the priority queue
 */
public class PriorityQueue<T extends Comparable<T>> extends SimpleQueue<T> {
	
	/**
     * Inserts the specified element into this priority queue.
     * If the element is null throw NullPointerException.
     * @param item the element to be inserted into this priority queue.
     * @return true (as specified by Collection.offer(E))
     */
	public boolean offer(T item) 	{
		//Time Complexity: O(N) where N is the number of items in the queue.
		//TODO: Your code below!!!
		if (item == null) throw new NullPointerException();

        // Build a new order in a temp queue using only public ops.
        SimpleQueue<T> tmp = new SimpleQueue<>();
        boolean inserted = false;
        int n = this.size();

        for (int i = 0; i < n; i++) {
            T cur = this.poll();                    // remove from this (front)
            if (!inserted && item.compareTo(cur) <= 0) {
                tmp.offer(item);                    // place item before cur
                inserted = true;
            }
            tmp.offer(cur);                         // keep cur in order
        }
        if (!inserted) tmp.offer(item);             // largest priority goes at end

        // Move back into this queue WITHOUT re-triggering our override
        while (tmp.size() > 0) super.offer(tmp.poll());
        return true;
	}
	
	/**
     * Updates the position of the specified element in this priority queue.
     * The element is assumed to be already in the queue if not found throw NoSuchElementException.
     * @param item the element to be updated in this priority queue.
     */
	public void update(T item) 	{
		//Time Complexity: O(N) where N is the number of items in the queue.
		//TODO: Your code below!!!

		SimpleQueue<T> tmp = new SimpleQueue<>();
        boolean found = false;
        int n = this.size();

        for (int i = 0; i < n; i++) {
            T cur = this.poll();
            if (!found && (cur == item || cur.equals(item))) {
                found = true;                       // skip it (remove)
            } else {
                tmp.offer(cur);
            }
        }
        if (!found) throw new NoSuchElementException();

        // Restore others, then reinsert item with priority
        while (tmp.size() > 0) super.offer(tmp.poll());
        this.offer(item); 
	}
}