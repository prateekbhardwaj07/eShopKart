package iris.ascendcs.ekartshop.commonservice.model.exceptions;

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