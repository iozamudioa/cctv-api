package mx.london18.cctv.adapters.in.rest.controller;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Spring Boot serves explicit static files, but does not automatically
 * translate a nested folder URL to its index.html.
 */
@RestController
public class PushTestPageController {

    @GetMapping({"/push-test", "/push-test/"})
    public ResponseEntity<Void> index() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/push-test/index.html"))
                .build();
    }
}
