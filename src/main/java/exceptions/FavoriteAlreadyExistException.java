package exceptions;
public class FavoriteAlreadyExistException extends Exception {
 private static final long serialVersionUID = 1L;
 
 public FavoriteAlreadyExistException()
  {
    super();
  }
  /**This exception is triggered if the question already exists 
  *@param s String of the exception
  */
  public FavoriteAlreadyExistException(String s)
  {
    super(s);
  }
}