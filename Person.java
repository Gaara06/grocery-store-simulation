//COMPLETE THIS CODE AND FIX JAVADOCS.

/**
 * A person in a grocery line.
 */
public class Person {

	/**
	 * Number of items the person has.
	 */
	private int items;
	/**
	 * Patience level of the person.
	 */
	private int patience;
	/**
	 * Initial patience value.
	 */
	private static final int START_PATIENCE = 70;

	/**
	 * This method sets up a person with a given number of items (int) and a counter for patience (int).
	 * The initial value for patience is 70.
	 * @param numItems number of items
	 */
	public Person(int numItems) {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		items = numItems;
		patience = START_PATIENCE;
		
		
	}
	
	/**
	 * This method decreases the patience value for this customer by 1.
	 * If the patience value is already 0, it remains 0.
	 */
	public void decreasePatience() {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		if(patience > 0){
			patience--;
		}else if(patience <= 0){
			patience = 0;
		}

	}

	/**
	 * This method returns the patience value for this customer.
	 * @return patience
	 */
	public int getPatience() {
		//Time Complexity: O(1)
		//TODO: Your code below!!!

		return patience;
	}
	
	/**
	 * This method returns how many items the person still has.
	 * @return items
	 */
	public int getNumItems() {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		return items;
	}
	
	/**
	 * This method removes one item from this person (i.e. "checks out" one item from this person.)
	 */
	public void removeItem() {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		if(items > 0){
			items--;
		}
	}
	
	/**
	 * This method indicates whether or not this person has any more items left to "check out".
	 * @return true if the person has no more items otherwise return false
	 */
	public boolean done() {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		return this.items <= 0;
	}
	
	/**
	 * This method makes a string representation of this person.
	 * @return String
	 */
	public String toString() {
		//ADD JAVADOC - BUT DO NOT CHANGE THIS METHOD.
		return "Person("+getNumItems()+")";
	}

	/**
	 * Helper method to know when a person is angry.
	 * @return true if patience is 0, false otherwise
	 */
	public boolean isAngry() { return patience < 11; }
}