package com.jlg.machine.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "email-config")
public class EmailConfig {

	private String from;
	private String to;
	private String engineeringTo;
	private String subject;
	private String errorText;
	private String host;
	private String inspectionAdmins;

	public EmailConfig(String from, String to, String engineeringTo, String subject, String errorText, String host, String inspectionAdmins) {
		super();
		this.from = from;
		this.to = to;
		this.engineeringTo = engineeringTo;
		this.subject = subject;
		this.errorText = errorText;
		this.host = host;
		this.inspectionAdmins = inspectionAdmins;
	}
	
	public EmailConfig() {	
	}
	public String getFrom() {
		return from;
	}
	public void setFrom(String from) {
		this.from = from;
	}
	public String getTo() {
		return to;
	}
	public void setTo(String to) {
		this.to = to;
	}
	public String getEngineeringTo() {
		return engineeringTo;
	}
	public void setEngineeringTo(String to) {
		this.engineeringTo = to;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getErrorText() {
		return errorText;
	}
	public void setErrorText(String errorText) {
		this.errorText = errorText;
	}
	public String getHost() {
		return host;
	}
	public void setHost(String host) {
		this.host = host;
	}
	public String getInspectionAdmins() {
		return inspectionAdmins;
	}

	public void setInspectionAdmins(String inspectionAdmins) {
		this.inspectionAdmins = inspectionAdmins;
	}

	@Override
	public String toString() {
		return "EmailConfig [from=" + from + ", to=" + to + ", errorText=" + errorText + "]";
	}

	@Bean
    public JavaMailSender javaMailService() {
        JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
        javaMailSender.setHost(host);
        return javaMailSender;
    }

}
