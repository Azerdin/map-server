package pg.map_server.exception;

import org.springframework.ws.soap.SoapFaultException;

public class RasterProcessingException  extends SoapFaultException {
    public RasterProcessingException(String message) {
        super(message);
    }
}