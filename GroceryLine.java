//COMPLETE THIS CODE AND FIX JAVADOCS.

/**
 * A grocery line implemented as a queue of Person objects.
 * The line also keeps track of customer feedback.
 */
public class GroceryLine extends SimpleQueue<Person> implements Comparable<GroceryLine> {



	/**
	 * A stack to keep track of customer feedback.
	 */
	private SimpleStack<CustomerFeedback> feedbackStack;

	/**
	 * The id of this grocery line.
	 */
	private int id;

	/**
	 * The customer currently being served in this line (if any).
	 */
	private Person customer;
	
	/**
	 * A class to represent customer feedback.
	 */
	private static class CustomerFeedback {
		/**
		 * The customer providing the feedback.
		 */
		private Person customer;
		/**
		 * The rating given by the customer.
		 */
		private int rating; 

		/**
		 * Creates a new CustomerFeedback object for the given customer.
		 * @param customer the customer providing the feedback
		 */
		public CustomerFeedback(Person customer) {
			//TODO
			this.customer = customer;
			this.rating = customer.getPatience() / 14;
		}

		/**
		 * Returns the rating given by the customer.
		 * @return the rating given by the customer
		 */
		public int getRating() {
			return this.rating;
		}
	}

	/**
	 * Constructor to initialize the grocery line.
	 * @param id the id of this grocery line
	 */
	public GroceryLine(int id) {
		//Time Complexity: O(1)
		//TODO: Your code below!!!
		this.id = id;
		this.feedbackStack = new SimpleStack<CustomerFeedback>();
	}
	

	/**
	 * Returns the id of this grocery line.
	 * @return the id of this grocery line
	 */
	public int getId() {
		//Time Complexity: O(1)
		return id;
	}
	
	/**
	 * Returns the total number of items for all people in this line.
	 * @return the total number of items for all people in this line
	 */
	public int itemsInLine() {
		//Time Complexity: O(N) where N is the number of customers in the line.
		int n = this.size();
		int total = 0;
		for(int i = 0; i < n; i++){
			Person p = this.poll();
			total += p.getNumItems();
			this.offer(p);
		}
		return total;
	}
	
	/**
	 * Helper method to compute the total number of items in a given line.
	 * @param line the grocery line to compute the total number of items for
	 * @return the total number of items in the given line
	 */
	protected int itemsInLine(GroceryLine line) {
		//Time Complexity: O(N) where N is the number of customers in the line.
		int n = line.size();
		int total = 0;
		for(int i = 0; i < n; i++){
			Person p = line.poll();
			total += p.getNumItems();
			line.offer(p);
		}
		return total;
	}

	
	
	/**
	 *  Compare one grocery line to another based on
	 *  the number of items in the line and then, if
	 *  the two lines are tied, by their id.
	 *  Compare functions work as follows:
	 *  Given two things (a and b) and a function call: a.compareTo(b),
	 *  the function will return an integer less than 0 if a is less than b
	 *  the function will return an integer greater than 0 if a is greater than b
	 *  the function will return 0 if a and b are equal
	 *  For example:
	 *  If this line contains 5 items and otherLine contains
	 *  100 items, then this function will return an integer
	 *  less than 0.
	 *  If this line contains 100 items and otherLine contains
	 *  0 items, then this function will return an integer
	 *  greater than 0.
	 *  If this line contains 5 items and otherLine contains
	 *  5 items, the ids will be compared. If this line has an
	 *  id of 10 and otherLine has an id of 2, then this function
	 *  will return an integer greater than 0.
	 *  @param otherLine the other grocery line to compare to this line
	 *  @return less than 0 if this line is "less than" otherLine, greater than 0 if this line is "greater than" other line, and 0 if the two lines are equal
	 */
	public int compareTo(GroceryLine otherLine) {
		//Time Complexity: O(M+N)
		//-- where M is the number of customers in the line.
		//-- and N, the number of customers in the other line.
		int a = this.itemsInLine();
		int b = otherLine.itemsInLine();
		if(a != b) return Integer.compare(a, b);
		return Integer.compare(this.id, otherLine.id);
	}
	
	/**
	 * Processes one item for the person at the front of this line.
	 * If the person has no more items after processing, the person
	 * is removed from the line and their feedback is recorded.
	 */
	public void processItem() {
		//Time Complexity: O(N) where N is the number of customers in the line.
		//TODO: Your code below!!!
		Person front = this.peek();
		if(front == null) return;

		front.removeItem();
		if(front.getNumItems() <= 0){
			this.feedbackStack.push(new CustomerFeedback(front));
			this.poll();
		}

	}

	/**
	 * This method returns a String representing this grocery line.
	 * @return a String representing this grocery line
	 */
	public String toString() {
		//Time Complexity: O(N) where N is the number of customers in the line.
		StringBuilder sb = new StringBuilder();
		sb.append(id).append(':');

		int n = this.size();
		int totalItems = 0;
		int angry = 0;

		SimpleQueue<Person> tmp = new SimpleQueue<>();

		// list persons and keep order
		for (int i = 0; i < n; i++) {
			Person p = this.poll();
			sb.append(p.toString());
			if (i < n - 1) sb.append(' ');

			totalItems += p.getNumItems();

			if(p.getPatience() < 11) angry++;
			tmp.offer(p);
		}

		for(int i = 0; i < n; i++){
			this.offer(tmp.poll());
		}
		
		sb.append('=').append(n)
		.append("shopper(s)with")
		.append(totalItems)
		.append("item(s)--")
		.append(angry).append("showingangryface!");

		return sb.toString();
	}

	/**
	 * Returns a String representing the last 5 customer ratings for this line.
	 * @return a String representing the last 5 customer ratings for this line
	 */
	public String getLastRatings() {
		//Time Complexity: O(N) where N is the number of customers in the line.
		if(feedbackStack.empty()) return "";

		StringBuilder sb = new StringBuilder();
		SimpleStack<CustomerFeedback> tmp = new SimpleStack<>();

		int k = 0;
		while(k < 5 && !feedbackStack.empty()){
			CustomerFeedback f = feedbackStack.pop();
			if(k>0) sb.append(' ');
			sb.append(f.getRating());
			tmp.push(f);
			k++;
		}

		while(!tmp.empty()) feedbackStack.push(tmp.pop());
		return sb.toString();
	}
	
}

