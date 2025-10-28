package iris.ascendcs.eshopkart.paymentservice.external.exception;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import iris.ascendcs.eshopkart.paymentservice.external.exception.model.ExceptionMessage;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ExceptionMessage> handleCustomException(CustomException exception) {
            return new ResponseEntity<>(new ExceptionMessage(exception.getMessage(), exception.getErrorCode()),
            		HttpStatusCode.valueOf(exception.getStatus()));
    }
}
