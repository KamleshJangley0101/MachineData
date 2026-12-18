package com.jlg.machine.exceptions;

import lombok.Getter;
import lombok.Setter;
import java.io.Serial;
import org.springframework.http.HttpStatusCode;

@Getter
@Setter
public class ApimServiceException extends BaseException {
  @Serial
  private static final long serialVersionUID = -6506876622714881638L;
  private String exceptionMessage;

  /**
   * HTTP status returned by the downstream service, when the failure originated downstream.
   * Null when the failure was raised locally.
   */
  private HttpStatusCode downstreamStatus;

  public ApimServiceException(String exceptionMessage) {
    super(exceptionMessage);
    this.exceptionMessage = exceptionMessage;
  }

  public ApimServiceException(String exceptionMessage, HttpStatusCode downstreamStatus) {
    super(exceptionMessage);
    this.exceptionMessage = exceptionMessage;
    this.downstreamStatus = downstreamStatus;
  }

  public ApimServiceException(InternalErrorMessage internalErrorMessage) {
    super(internalErrorMessage);
  }

  public ApimServiceException(InternalErrorMessage internalErrorMessage, String message) {
    super(internalErrorMessage, message);
  }
}
