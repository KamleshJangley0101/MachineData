package com.jlg.machine.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.jlg.gateway.core.email.EmailService;
import com.jlg.machine.config.EmailConfig;
import com.jlg.machine.config.ServiceConfig;
import com.jlg.machine.dto.PDIMachine;
import com.jlg.machine.dto.SimpleErrorList;
import com.jlg.machine.exceptions.ErrorMessage;
import com.jlg.machine.exceptions.ErrorResponse;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.jlg.gateway.core.email.GraphMailClient;
import java.util.List;

@Component
public class EmailUtilCore {
  private static final Logger LOG = LoggerFactory.getLogger(EmailUtilCore.class);
  private static final String MSG_START = "There was an error condition met. Here is the resulting error: ";
  private static final String PARTS_MSG_START = "The Parts Manual Upload has completed for file: %s . ";
  private static final String PARTS_FAIL_MSG_START = "Here is the list of errors: %s";
  private static final String PARTS_SUCCESS_MSG_START = "All serial numbers were upserted successfully.";
  private static final String PARTS_SUBJECT = "Excel Upload Complete for Parts Manuals";
  private static final String MPDI_SUBJECT = "PDI Inspection for %s";
  private static final String MPDI_MSG = "Attached is the inspection PDF for file %s";
  private static final String DEV = "DEV";
  private static final String TEST = "TEST";
  private static final String ADS_SUPPORT = "onlineexpress.dt.support@jlg.com";

  private EmailService emailService;

  @Autowired
  EmailConfig emailConfig;
  @Autowired
  ServiceConfig serviceConfig;
  @Value("${ads.email.azure.secret}")
  private String secret;

  @Value("${ads.email.azure.clientId}")
  private String clientId;

  @Value("${ads.email.azure.tenantId}")
  private String tenantId;

  @PostConstruct
  private void initializeEmailService() {
    GraphMailClient graphMailClient = new GraphMailClient(clientId,secret,tenantId);
    this.emailService = new EmailService(graphMailClient);
  }

  public void sendEmail(ErrorResponse errorResponse) throws JsonProcessingException {
    String emailSubject = String.format("%s Message Failure - %s", errorResponse.getService(), serviceConfig.getAksEnv());
    ObjectMapper objectMapper = new ObjectMapper();
    if(!serviceConfig.isEmailEnabled()){
      LOG.info("Error emails are disabled");
    }else if (errorResponse.getService() == null){
      LOG.info("Service is null");
    }else{
      sendMail(emailConfig.getFrom(), emailConfig.getTo(), emailSubject, MSG_START+objectMapper.writeValueAsString(errorResponse));
    }
  }
  public void sendEmail(ErrorMessage errorMessage) throws JsonProcessingException{
    String emailSubject = String.format("%s Message Failure - %s", errorMessage.getService(), serviceConfig.getAksEnv());
    ObjectMapper objectMapper = new ObjectMapper();
    if(!serviceConfig.isEmailEnabled()){
      LOG.info("Error emails are disabled");
    }else if (errorMessage.getService() == null){
      LOG.info("Service is null");
    }else{
      sendMail(emailConfig.getFrom(), emailConfig.getTo(), emailSubject, MSG_START+objectMapper.writeValueAsString(errorMessage));
    }
  }
  public void sendEngineeringEmail(ErrorResponse errorResponse) throws JsonProcessingException{
    String emailSubject = String.format("%s Message Failure - %s", errorResponse.getService(), serviceConfig.getAksEnv());
    ObjectMapper objectMapper = new ObjectMapper();
    if(!serviceConfig.isEmailEnabled()){
      LOG.info("Error emails are disabled");
    }else if (errorResponse.getService() == null){
      LOG.info("Service is null");
    }else{
      sendMail(emailConfig.getFrom(), String.format("%s,%s", emailConfig.getTo(), emailConfig.getEngineeringTo()), emailSubject, MSG_START+objectMapper.writeValueAsString(errorResponse));
    }
  }
  public void sendInspectionLoadMachineEmail(List<PDIMachine> machinesFailureList){
    String emailSubject = "Inspection - mPDI Load Machines in "+serviceConfig.getAksEnv();

    if(!serviceConfig.isEmailEnabled()){
      LOG.info("Error emails are disabled");
    }else{
      sendMail(emailConfig.getFrom(), ADS_SUPPORT, emailSubject, MSG_START+" PDI Machines that failed to get added: "+new Gson().toJson(machinesFailureList));
    }
  }

  public void sendInspectionLoadMachineEmailNoProductCode(String message){
    String emailSubject = "Inspection - mPDI Load Machines - No Product Code Found - " +serviceConfig.getAksEnv();

    if(!serviceConfig.isEmailEnabled()){
      LOG.info("Error emails are disabled");
    }else{
      sendMail(emailConfig.getFrom(), emailConfig.getInspectionAdmins(), emailSubject, message);
    }
  }

  public void sendInspectionSubmittedEmailToAdmins(String serialNumber, Long inspectionId){
    String emailSubject = "New PDI Audit - Serial: " + serialNumber;
    String oleUrl = "";
    if (serviceConfig.getAksEnv().equals(DEV)) {
      oleUrl = "onlineexpress-d.jlg.com";
    } else if(serviceConfig.getAksEnv().equals(TEST)) {
      oleUrl = "onlineexpress-t.jlg.com";
    }else {
      oleUrl = "onlineexpress.jlg.com";
    }

    String body = "PDI ready for review - Serial: <a href=\"https://"+oleUrl+"/clearsky/inspections/"+inspectionId+"\">"+serialNumber+"</a>";

    if(!serviceConfig.isEmailEnabled()){
      LOG.info("Error emails are disabled");
    }else{
      sendMail(emailConfig.getFrom(), emailConfig.getInspectionAdmins(), emailSubject, body);
    }
  }

  public void sendErrorCompleteAndSubmitInspectionEmail(String errorMessage, ErrorResponse errorResponse){
    String emailSubject = "Inspection - mPDI Inspection Complete failed in "+serviceConfig.getAksEnv();
    sendMail(emailConfig.getFrom(), ADS_SUPPORT, emailSubject, MSG_START+errorMessage+" "+new Gson().toJson(errorResponse));
  }

  public void sendPartsManualEmail(String fileName, SimpleErrorList errorList) throws JsonProcessingException{
    String body = "";
    if(errorList.getErrors().size() > 0)
    {
      StringBuffer sb = new StringBuffer();
      for (String error : errorList.getErrors())
      {
        sb.append(error);
        sb.append("\n");
      }
      body = String.format(PARTS_MSG_START, fileName) + String.format(PARTS_FAIL_MSG_START, sb.toString());
    }else {
      body = String.format(PARTS_MSG_START, fileName) + PARTS_SUCCESS_MSG_START;
    }

    sendMail(emailConfig.getFrom(), ADS_SUPPORT, PARTS_SUBJECT, body);
  }

  public void sendEmailWithAttachmentByteArray(byte[] pdfByteArray, String fileName, String serialNumber, String customerNotificationEmail) throws JsonProcessingException{
    sendMailWithAttachmentByteArray(customerNotificationEmail, String.format(MPDI_SUBJECT, serialNumber), String.format(MPDI_MSG, fileName), pdfByteArray, fileName);
  }

  public void sendCustomerNullMail(String msg) {    
    String to = ADS_SUPPORT;
    try{
      LOG.info("Sending email to {} . Message : {}", to, msg);
      sendMail("noreply_ADSServices@jlg.com",to, "Gateway Machine Data Service - Customer Number list is Null", msg);
      LOG.info("Email successfully sent to {} . Subject : {}", to, msg);
    }
    catch(Exception e){
      LOG.error("Sending email to {} . Subject : {}", to, msg);
      e.printStackTrace();
    }
  }

  public void sendMailTest() {
    sendMail(null,"rkukreja@jlg.com", "Test mail", "Test mail");
  }
  private void sendMail(String from, String to, String subject, String msg) {

    LOG.info("Sending email to {} . Subject : {}", to, msg);
    try{
      emailService.sendEmail("noreply_ADSServices@jlg.com",to.split(","), null, subject, msg);
      LOG.info("Email successfully sent to {} . Subject : {}", to, msg);
    }
    catch(Exception e){
      LOG.error("Sending email to {} . Subject : {}", to, msg);
      e.printStackTrace();
    }
  }

  private void sendMailWithAttachmentByteArray(String to, String subject, String msg, byte[] pdfByteArray, String fileName) {

    LOG.info("Sending email with attachment to {} . Subject : {}", to, msg);
    try{
      emailService.sendMailWithAttachmentByteArray("noreply_ADSServices@jlg.com", to.split(","),null, subject, msg, pdfByteArray, fileName);
      LOG.info("Email successfully sent to {} . Subject : {}", to, msg);
    }
    catch(Exception e){
      LOG.error("Error Sending email with attachment to {} . Subject : {}", to, msg);
      e.printStackTrace();
    }
  }
}
