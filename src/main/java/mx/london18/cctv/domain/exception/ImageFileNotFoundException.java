package mx.london18.cctv.domain.exception;

public class ImageFileNotFoundException extends RuntimeException {

    public ImageFileNotFoundException(String path) {
        super("Image file not found at path: " + path);
    }

}
