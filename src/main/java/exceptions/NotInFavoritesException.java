package exceptions;
public class NotInFavoritesException extends Exception {
 private static final long serialVersionUID = 1L;
 
 public NotInFavoritesException()
  {
    super();
  }
  /**This exception is triggered if the question already exists 
  *@param s String of the exception
  */
  public NotInFavoritesException(String s)
  {
    super(s);
  }
}