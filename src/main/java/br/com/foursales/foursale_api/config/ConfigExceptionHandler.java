package br.com.foursales.foursale_api.config;

import br.com.foursales.foursale_api.exceptions.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@SuppressWarnings("ClassEscapesDefinedScope")
@ControllerAdvice
public class ConfigExceptionHandler {

    record BodyError(String message) {}

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<BodyError> baseException(BaseException e) {
        log.error("Error", e);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BodyError(e.getMessage()));
    }

}
