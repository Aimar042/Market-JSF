package exceptions;

public class UserNotExistException extends Exception{
	private static final long serialVersionUID = 1L;
	 
	 public UserNotExistException()
	  {
	    super();
	  }
	  /**This exception is triggered if the question already exists 
	  *@param s String of the exception
	  */
	  public UserNotExistException(String s)
	  {
	    super(s);
	  }
}
