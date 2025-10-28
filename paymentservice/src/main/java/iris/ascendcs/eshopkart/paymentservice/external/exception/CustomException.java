package iris.ascendcs.eshopkart.paymentservice.external.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomException extends RuntimeException {
    private String errorCode;
    private int status;

    public CustomException(String message,String errorCode,Integer status){
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }
}
