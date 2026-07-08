package mx.london18.cctv.domain.exception;

public class CameraNotFoundException extends RuntimeException {

    public CameraNotFoundException(String cameraCode) {
        super("Camera not found code: " + cameraCode);
    }

}
