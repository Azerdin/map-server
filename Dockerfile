FROM eclipse-temurin:21-jdk-jammy AS runtime

# Instalacja GDAL na ARM64 (Ubuntu 22.04)
RUN apt-get update && apt-get install python3 python3-pip -y && apt-get install gdal-bin libgdal-dev -y && rm -rf /var/lib/apt/lists/*

ENV GDAL_DATA=/usr/share/gdal

WORKDIR /app

COPY target/*.jar app.jar
COPY kalisz.tif /app/kalisz.tif
RUN mkdir -p /app/temp

ENV SPRING_APPLICATION_NAME="map-server"
ENV RASTER_PATH="/app/kalisz.tif"
ENV RASTER_TEMP_DIRECTORY="/app/temp"

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar","--spring.application.name=${SPRING_APPLICATION_NAME}","--raster.path=${RASTER_PATH}","--raster.temp.directory=${RASTER_TEMP_DIRECTORY}"]
