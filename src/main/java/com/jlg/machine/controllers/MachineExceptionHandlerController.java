package com.jlg.machine.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jlg.machine.exceptions.ApimErrorResponse;
import com.jlg.machine.exceptions.ApimServiceException;
import com.jlg.machine.exceptions.BadRequestException;
import com.jlg.machine.exceptions.CSRProcessorException;
import com.jlg.machine.exceptions.ConflictException;
import com.jlg.machine.exceptions.EntryInDBException;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorCode;
import com.jlg.machine.exceptions.ErrorMessage;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.exceptions.ForbiddenActionException;
import com.jlg.machine.exceptions.InternalServiceException;
import com.jlg.machine.exceptions.InternalServiceTimeoutException;
import com.jlg.machine.exceptions.NotFoundException;
import com.jlg.machine.exceptions.ServiceException;
import com.jlg.machine.exceptions.UnauthorizedActionException;
import com.jlg.machine.exceptions.ValidationException;
import com.jlg.machine.util.EmailUtilCore;

@ControllerAdvice
public class MachineExceptionHandlerController { // extends ResponseEntityExceptionHandler {

  private static final String GENERIC_SERVICE = "ClearSky Smart Fleet";
  private static final String DEFAULT_SYSTEM = "Machine Data Service";
  //private static final String NOT_FOUND_EC = "MD00002";
  private static final String GF_VALIDATION_EC = "MD00003";
  private static final String DUPLICATE_DB_PROVISION = "MD00004";
  private static final Logger LOG = LoggerFactory.getLogger(
      MachineExceptionHandlerController.class);
  @Autowired
  EmailUtilCore emailUtil;

  /**
   * Maps a downstream failure onto the status we return to the caller.
   *
   * <p>A downstream outage must never be reported as a success, and must not be reported as a
   * client error either - callers cannot fix a request that was already valid. Every server-side
   * failure (500/502/503/504 and any other 5xx, plus local failures where no downstream status is
   * known) is logged with its real cause and returned to the caller as a generic 500. Downstream
   * 4xx are passed through, since those are genuine client errors the caller can act on.
   */
  private HttpStatusCode resolveDownstreamStatus(HttpStatusCode downstreamStatus) {
    if (downstreamStatus == null) {
      return HttpStatus.INTERNAL_SERVER_ERROR;
    }
    // Server-side failures (500/502/503/504 and any other 5xx) are never surfaced verbatim.
    // The real status/cause is logged, but the caller always receives a generic 500 so that
    // internal topology and downstream failure detail are not leaked.
    if (downstreamStatus.is5xxServerError()) {
      return HttpStatus.INTERNAL_SERVER_ERROR;
    }
    return downstreamStatus;
  }

  /**
   * Logs the true downstream failure and reports whether the caller must receive the generic
   * 500 response instead of the downstream detail.
   */
  private boolean isServerError(HttpStatusCode downstreamStatus, String exceptionName,
      String message) {
    boolean serverError = downstreamStatus == null || downstreamStatus.is5xxServerError();
    if (serverError) {
      LOG.error(
          "{} : downstream status {} - returning generic 500 to caller. Actual error : {}",
          exceptionName, downstreamStatus, message);
    }
    return serverError;
  }

  @ExceptionHandler(value = {UnauthorizedActionException.class})
  public ResponseEntity<ErrorResponse> handleAuthenticationException(
      final UnauthorizedActionException ex, final WebRequest request)
      throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    emailUtil.sendEmail(ex.getErrorResponse());
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getErrorResponse());
  }

  @ExceptionHandler({BadRequestException.class})
  public ResponseEntity<ErrorResponse> handleBadRequestException(final BadRequestException ex,
      final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    emailUtil.sendEmail(ex.getErrorResponse());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getErrorResponse());
  }

  @ExceptionHandler({EntryInDBException.class})
  public ResponseEntity<ErrorResponse> handleEntryInDBException(final EntryInDBException ex,
      final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    String errorMessage = "This CM Serial Number already exists in the provisioning database.";
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses(errorMessage));
    ErrorResponse errorResponse = new ErrorResponse(DUPLICATE_DB_PROVISION, "errorMessage", "",
        errorId, errorCauses, DEFAULT_SYSTEM + " - Cert Provisioning");
    emailUtil.sendEmail(errorResponse);
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
  }

  @ExceptionHandler({NotFoundException.class})
  public ResponseEntity<ErrorResponse> handleNotFoundException(final NotFoundException ex,
      final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses(ex.getMessage()));
    ErrorResponse errorResponse = new ErrorResponse(errorId, "NotFoundException", "", errorId,
        errorCauses, DEFAULT_SYSTEM);
    emailUtil.sendEmail(errorResponse);
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
  }

  @ExceptionHandler({ConflictException.class})
  public ResponseEntity<ErrorResponse> handleConflictException(final ConflictException ex,
      final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses(ex.getMessage()));
    ErrorResponse errorResponse = new ErrorResponse(errorId, "ConflictException", "", errorId,
        errorCauses, DEFAULT_SYSTEM);
    emailUtil.sendEmail(errorResponse);
    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
  }


  @ExceptionHandler({ForbiddenActionException.class})
  public ResponseEntity<ErrorResponse> handleForbiddenActionException(
      final ForbiddenActionException ex, final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    emailUtil.sendEmail(ex.getErrorResponse());
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getErrorResponse());
  }

  @ExceptionHandler({ValidationException.class})
  public ResponseEntity<ErrorResponse> handleValidationException(final ValidationException ex,
      final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses(ex.getExceptionMessage()));
    ErrorResponse errorResponse = new ErrorResponse(GF_VALIDATION_EC, "Validation Exception Thrown",
        "", errorId, errorCauses, ex.getMicroservice());
    //emailUtil.sendEmail(errorResponse);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  @ExceptionHandler({InternalServiceException.class})
  public ResponseEntity<Object> handleInternalServiceException(
      final InternalServiceException ex, final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    var message = ex.getExceptionMessage();
    errorCauses.add(new ErrorCauses(message));
    ErrorResponse errorResponse = new ErrorResponse(errorId,
        "Internal Machine Data Exception Thrown", "", errorId, errorCauses, DEFAULT_SYSTEM);
    emailUtil.sendEmail(errorResponse);

    // Local failures with no downstream status keep the existing generic 500 behaviour.
    if (ex.getDownstreamStatus() == null) {
      LOG.error("{} : no downstream status - returning generic 500 to caller. Actual error : {}",
          ex.getClass().getSimpleName(), message);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApimErrorResponse());
    }

    // Non-APIM endpoints are not customer facing: return the real downstream status and cause.
    HttpStatusCode status = ex.getDownstreamStatus();
    LOG.error("Returning downstream status {} for InternalServiceException. Actual error : {}",
        status, message);
    return ResponseEntity.status(status).body(errorResponse);
  }

  @ExceptionHandler({InternalServiceTimeoutException.class})
  public ResponseEntity<ApimErrorResponse> handleInternalServiceTimeoutException(
      final InternalServiceTimeoutException ex, final WebRequest request)
      throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses(ex.getExceptionMessage()));
    ErrorResponse errorResponse = new ErrorResponse(errorId,
        "Internal Machine Data Exception Thrown", "", errorId, errorCauses, DEFAULT_SYSTEM);
    emailUtil.sendEngineeringEmail(errorResponse);
    // A downstream timeout is a gateway timeout (504) server side, logged in full here, but the
    // caller receives the generic 500 response.
    LOG.error("InternalServiceTimeoutException : downstream gateway timeout (504) - returning "
        + "generic 500 to caller. Actual error : {}", ex.getExceptionMessage());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApimErrorResponse());
  }

  @ExceptionHandler({ApimServiceException.class})
  public ResponseEntity<ApimErrorResponse> handleApimServiceException(
      final ApimServiceException ex) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    var errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses(ex.getMessage()));
    ErrorResponse errorResponse = new ErrorResponse(errorId, "APIM Service Error Thrown", "",
        errorId, errorCauses, DEFAULT_SYSTEM);
    emailUtil.sendEngineeringEmail(errorResponse);

    // Server-side failures are logged in full, but the caller only ever sees the generic 500.
    if (isServerError(ex.getDownstreamStatus(), ex.getClass().getSimpleName(), ex.getMessage())) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApimErrorResponse());
    }

    HttpStatusCode status = resolveDownstreamStatus(ex.getDownstreamStatus());
    LOG.info("Returning status {} for ApimServiceException (downstream status {})", status,
        ex.getDownstreamStatus());
    // Return Generic APIM Error Response
    return ResponseEntity.status(status).body(new ApimErrorResponse());
  }

  @ExceptionHandler({JpaSystemException.class})
  public ResponseEntity<ApimErrorResponse> handleJpaSystemException(final Exception ex) {
    LOG.error("JpaSystemException : returning generic 500 to caller. Actual error : {}",
        ex.getMessage(), ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApimErrorResponse());
  }

  @ExceptionHandler({Exception.class})
  public ResponseEntity<ApimErrorResponse> handleGenericException(final Exception ex,
      final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses(ex.getMessage()));
    ErrorResponse errorResponse = new ErrorResponse(errorId,
        "Internal Machine Data Exception Thrown", "", errorId, errorCauses, DEFAULT_SYSTEM);
    emailUtil.sendEmail(errorResponse);
    LOG.error("{} : returning generic 500 to caller. errorId {}. Actual error : {}",
        ex.getClass().getSimpleName(), errorId, ex.getMessage(), ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApimErrorResponse());
  }

  @ExceptionHandler({CSRProcessorException.class})
  public ResponseEntity<ErrorResponse> handleCSRProcessorException(final CSRProcessorException ex,
      final WebRequest request) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    emailUtil.sendEmail(ex.getErrorResponse());
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getErrorResponse());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach(error ->
        errors.put(error.getField(), error.getDefaultMessage())
    );
    return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
    errorCauses.add(new ErrorCauses("Invalid request body: " + ex.getMessage()));
    ErrorResponse errorResponse = new ErrorResponse(errorId, "HttpMessageNotReadableException", "", errorId,errorCauses, DEFAULT_SYSTEM);
    emailUtil.sendEmail(errorResponse);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  @ExceptionHandler(ServiceException.class)
  public ResponseEntity<ErrorMessage> handleServiceException(ServiceException ex) throws JsonProcessingException {
    LOG.info(ex.getClass().getName());
    String errorId = UUID.randomUUID().toString().replace("-", "");
    ErrorMessage em = ex.getErrorMessage();
    em.getErrors().add(new ErrorCode("errorId", errorId));
    emailUtil.sendEmail(em);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(em);
  }

}