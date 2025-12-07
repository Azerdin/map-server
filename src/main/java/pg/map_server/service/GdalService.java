package pg.map_server.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Service
public class GdalService {

    @Value("${raster.path}")
    private String rasterPath;

    @Value("${raster.temp.directory}")
    private String temp;

    @PostConstruct
    public void readRaster() {
        prepareTempDirectory();
    }

    private void prepareTempDirectory() {
        File dir = new File(temp);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public String gdalTranslate(Extent extent) throws IOException, InterruptedException {
        String outputFilePath = getOutputRasterName();
        runGdalCommand("gdal_translate -of PNG -projwin " + extent.get() + " -outsize " + MinatureProperties.get() + " " + rasterPath + " " +  outputFilePath);
        System.out.println("gdal_translate -of PNG -projwin " + extent.get() + " -outsize " + MinatureProperties.get() + " " + rasterPath + " " +  outputFilePath);
        return readFile(outputFilePath);
    }

    public String gdalTranslate() throws IOException, InterruptedException {
        String outputFilePath = getOutputRasterName();
        runGdalCommand("gdal_translate -of PNG -outsize " + MinatureProperties.get() + " " +  rasterPath + " " + outputFilePath);
        return readFile(outputFilePath);
    }

    private double [] getTransformMatrix(String gdalResponse) {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(gdalResponse);

        JsonNode gtNode = root
                .path("geoTransform");

        if (!gtNode.isArray()) {
            throw new RuntimeException("Nie znaleziono geotransformacji w outputcie gdalinfo.");
        }

        double[] gt = new double[6];
        for (int i = 0; i < 6; i++) {
            gt[i] = gtNode.get(i).asDouble();
        }
        return gt;
    }

    public Extent pixelToGeo(double x1, double y1, double x2, double y2) throws IOException, InterruptedException {
        String gdalResponse = gdalInfo();
        double[] gt = getTransformMatrix(gdalResponse);
        double maxX = gt[0] + x1 * gt[1] + y1 * gt[2];
        double minY = gt[3] + x1 * gt[4] + y1 * gt[5];
        double minX = gt[0] + x2 * gt[1] + y2 * gt[2];
        double maxY= gt[3] + x2 * gt[4] + y2 * gt[5];
        return new Extent(minX, maxY, maxX, minY);
    }

    private String gdalInfo() throws IOException, InterruptedException {
        return runGdalCommand( "gdalinfo -json " + rasterPath);
    }

    private String runGdalCommand(String command) throws IOException, InterruptedException {
        Process process = new ProcessBuilder()
                .command("bash", "-c", command)
                .redirectErrorStream(true)
                .start();

        StringBuilder stringBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }
        }

        process.waitFor();
        return stringBuilder.toString();
    }


    private String readFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            byte[] fileBytes = Files.readAllBytes(path);
            String base64String = Base64.getEncoder().encodeToString(fileBytes);

            return base64String;
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            new File(filePath).delete();
        }
    }

    private String getOutputRasterName() {
        UUID id = UUID.randomUUID();
        String s = id.toString();
        return temp + "/" + s + ".png";
    }
}
