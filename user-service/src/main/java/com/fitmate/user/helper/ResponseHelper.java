package com.fitmate.user.helper;

import com.fitmate.user.model.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ResponseHelper<T> {

    public ResponseEntity<T> getSuccessResponse(final T response) {
        final ResponseEntity<T> responseEntity = new ResponseEntity<>();
        responseEntity.setStatus("SUCCESS");
        responseEntity.setStatusCode(HttpStatus.OK.value());
        responseEntity.setResponse(response);
        return responseEntity;
    }

    public ResponseEntity<T> getBadRequestResponse(final Map<String, String> errorMap) {
        final ResponseEntity<T> responseEntity = new ResponseEntity<>();
        responseEntity.setStatus("FAILURE");
        responseEntity.setStatusCode(HttpStatus.BAD_REQUEST.value());
        responseEntity.setError(errorMap);
        return responseEntity;
    }

    public ResponseEntity<T> getFailureResponse(final String error) {
        final ResponseEntity<T> responseEntity = new ResponseEntity<>();
        responseEntity.setStatus("FAILURE");
        responseEntity.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        responseEntity.setError(error);
        return responseEntity;
    }
}
