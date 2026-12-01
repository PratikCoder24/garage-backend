package Garage_System.exception;

public class FuelImageAnalysisException extends RuntimeException{
    public FuelImageAnalysisException(String message){
        super(message);
    }

    public FuelImageAnalysisException(String message, Throwable cause){
        super(message,cause);
    }
}
