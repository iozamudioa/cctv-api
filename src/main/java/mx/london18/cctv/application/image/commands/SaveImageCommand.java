package mx.london18.cctv.application.image.commands;

public record SaveImageCommand(String cameraCode, String absolutePath) {
}

