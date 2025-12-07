package pg.map_server.controller;
import com.example.raster.GetRaster;
import com.example.raster.GetRasterByCoordinatesRequest;
import com.example.raster.GetRasterByPixelsRequest;
import com.example.raster.GetRasterResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import pg.map_server.exception.RasterProcessingException;
import pg.map_server.service.Extent;
import pg.map_server.service.GdalService;

import java.io.IOException;

@Endpoint
public class EndpointRaster {

    private static final String NAMESPACE_URI = "http://example.com/raster";

    @Autowired
    private GdalService gdalService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getRaster")
    @ResponsePayload
    public GetRasterResponse getRasterByPixels(@RequestPayload GetRaster request) {
        GetRasterResponse response = new GetRasterResponse();
        try {
            response.setImage(gdalService.gdalTranslate());
            return response;
        } catch (IOException | InterruptedException e) {
            throw new RasterProcessingException(e.getMessage());
        }
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getRasterByCoordinatesRequest")
    @ResponsePayload
    public GetRasterResponse getRasterByCoordinates(@RequestPayload GetRasterByCoordinatesRequest request) {
        GetRasterResponse response = new GetRasterResponse();
        double minX = request.getMinX();
        double maxY = request.getMaxY();
        double maxX = request.getMaxX();
        double minY = request.getMinY();

        Extent extent = new Extent(minX, maxY, maxX, minY);
        try {
            response.setImage(gdalService.gdalTranslate(extent));
            return response;
        } catch (IOException | InterruptedException e) {
            throw new RasterProcessingException(e.getMessage());
        }
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getRasterByPixelsRequest")
    @ResponsePayload
    public GetRasterResponse getRasterByPixels(@RequestPayload GetRasterByPixelsRequest request) {
        GetRasterResponse response = new GetRasterResponse();
        double minX = request.getMinX();
        double maxY = request.getMaxY();
        double maxX = request.getMaxX();
        double minY = request.getMinY();
        try {
            Extent extent = gdalService.pixelToGeo(minX, maxY, maxX, minY);
            response.setImage(gdalService.gdalTranslate(extent));
            return response;
        } catch (IOException | InterruptedException e) {
            throw new RasterProcessingException(e.getMessage());
        }
    }


}
