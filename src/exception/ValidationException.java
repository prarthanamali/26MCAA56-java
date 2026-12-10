package exception;

/**
 * KJU HOSTEL MANAGEMENT SYSTEM - PHASE 2
 * 
 * Package: exception
 * Class: ValidationException
 * Purpose: Custom checked exception used for handling invalid user inputs
 * 
 * Concepts demonstrated:
 * 1. Custom Exception by extending java.lang.Exception
 * 2. Constructor passing error message to superclass
 */
public class ValidationException extends Exception {

    // Constructor accepting a user-friendly error message
    public ValidationException(String message) {
        super(message);
    }
}
