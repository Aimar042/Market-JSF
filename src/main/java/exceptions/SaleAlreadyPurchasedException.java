package exceptions;

public class SaleAlreadyPurchasedException extends Exception{
	private static final long serialVersionUID = 1L;
	 
	 public SaleAlreadyPurchasedException()
	  {
	    super();
	  }
	  /**This exception is triggered if the question already exists 
	  *@param s String of the exception
	  */
	  public SaleAlreadyPurchasedException(String s)
	  {
	    super(s);
	  }
}
