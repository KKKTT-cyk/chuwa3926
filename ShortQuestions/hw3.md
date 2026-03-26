Question 1:
Throwable includes exception and error.

Error: code cannot catch it, typically environment errors. OutOfMemoryError
Exception: code can catch it. Like NullPointer Exception, IOException.

Question 2:
Checked means you should use try catch to catch it or you cannot compile. Like FileNotFoundException
Unchecked means logically bug usually, you do not need to try catch, like NullPointerException.

Question 3:
3
Finnally covers all, whatever other returns, we return the number in finally.

Question 4:
Throw: an action, throw an exception.
Throws: declare what exceptions could be thrown here.

Question 5:
Error 3:
Finally execute before catch, so it returns the exception in the finally block.

Question 6: No. Enum itself implicitly extend java.lang.Enum, so because of java inheritance it cannot extend a class.
Yes, it can be treated a special type of class to extend interfaces.

Question 7:
PENDING -> 0 -> 0,
PROCESSING -> 1 -> 1, 
COMPLETED -> 2 -> 2;

Question 8:
Aspect Aggregate vs Composition
Relationship Type weak as a vs strong part of
Lifecycle independent vs dependent
Object Creation Location outside vs inside
UML Symbol hollow diamond vs filled diamond
Example House vs occupant/House vs floor

Question 9: because book is created outside library, library distroyed book exists
So it must be aggregate

Question 10: private static instance variable
private constructor
public static getInstance method

Question 11:
eager creates instancce first, create instance when load
lazy loading creates instance when first needed

Question 12:
instance constructor MUST be private
must use violatile to ensure sequence
double checking with lock