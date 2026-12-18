/**
 *
 */
package com.jlg.machine.exceptions;

import java.io.Serial;
import org.springframework.http.HttpStatusCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @author jhines
 *
 */
@Setter
@Getter
public class InternalServiceException extends BaseException {

  @Serial
  private static final long serialVersionUID = -305505412180588528L;
  private String exceptionMessage;

  /**
   * HTTP status returned by the downstream service (QAPI, CertMgr, etc.), when the failure
   * originated downstream. Null when the failure was raised locally.
   */
  private HttpStatusCode downstreamStatus;

  public InternalServiceException(String exceptionMessage) {
    super(exceptionMessage);
    this.exceptionMessage = exceptionMessage;
  }

  public InternalServiceException(String exceptionMessage, HttpStatusCode downstreamStatus) {
    super(exceptionMessage);
    this.exceptionMessage = exceptionMessage;
    this.downstreamStatus = downstreamStatus;
  }

  public InternalServiceException(InternalErrorMessage internalErrorMessage) {
    super(internalErrorMessage);
  }

  public InternalServiceException(InternalErrorMessage internalErrorMessage, String message) {
    super(internalErrorMessage, message);
  }

}
