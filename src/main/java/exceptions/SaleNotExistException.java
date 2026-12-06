package exceptions;

public class SaleNotExistException extends Exception{
	private static final long serialVersionUID = 1L;
	 
	 public SaleNotExistException()
	  {
	    super();
	  }
	  /**This exception is triggered if the question already exists 
	  *@param s String of the exception
	  */
	  public SaleNotExistException(String s)
	  {
	    super(s);
	  }
}
