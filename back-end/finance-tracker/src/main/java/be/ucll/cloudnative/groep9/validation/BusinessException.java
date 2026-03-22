package be.ucll.cloudnative.groep9.validation;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
