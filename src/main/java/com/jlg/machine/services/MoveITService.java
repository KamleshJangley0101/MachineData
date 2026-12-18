package com.jlg.machine.services;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.SSLException;

import org.apache.fop.apps.MimeConstants;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.machine.config.MoveITConfig;
import com.jlg.machine.dto.GetFileMoveItResponse;
import com.jlg.machine.dto.GetMoveItTokenResponse;
import com.jlg.machine.dto.MoveItErrorResponse;
import com.jlg.machine.dto.UploadPDFToMoveItFolderResponse;
import com.jlg.machine.exceptions.ConflictException;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.exceptions.InternalServiceException;
import com.jlg.machine.exceptions.NotFoundException;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;


@Service
public class MoveITService extends BaseService {
	
	private static Logger LOG = LoggerFactory.getLogger(MoveITService.class);
	private static final String GRANT_TYPE = "password";
	private static final String CONFLICT_MESSAGE = "There was a conflict adding the file to MoveIt since the file by name already exists.";
	private static WebClient webClient;
	
	@Autowired MoveITConfig moveItConfig;
	
	/**
	 * This method calls MoveIT for getting Access Token
	 */
	private GetMoveItTokenResponse getAccessToken()
	{
		LOG.info("Start - getAccessToken.");

		String responseJSON = "";		
		GetMoveItTokenResponse getMoveItTokenResponse = new GetMoveItTokenResponse();
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
	        formData.add("grant_type", GRANT_TYPE);
	        formData.add("username", moveItConfig.getUsername());
	        formData.add("password", moveItConfig.getPassword());	        
	        
			traceRequest(moveItConfig.getServiceBaseUri() + moveItConfig.getTokenUri(), "POST", "grant_type=password, username="+moveItConfig.getUsername()+", password = ******");
			responseJSON = webClient.post()
                .uri(moveItConfig.getTokenUri())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(formData)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                	    response -> Mono.empty() // response.bodyToMono(String.class).map(body -> new NotFoundException(getErrorResponse(body)))
                		)
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(serviceTimeout))                               
                .block();
			
			traceResponse(200, "OK", responseJSON);			
			getMoveItTokenResponse = objectMapper.readValue(responseJSON, GetMoveItTokenResponse.class);
			
			LOG.info("End - getAccessToken");
		} catch (JSONException e) {
    		LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
            throw new InternalServiceException(e.getMessage());
		} catch (JsonMappingException e) {
			e.printStackTrace();
			throw new InternalServiceException(e.getMessage());
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			throw new InternalServiceException(e.getMessage());
		} catch (Exception ioe) {
		  ioe.printStackTrace();
	      LOG.error("MoveIt Service Error throw exception: {} RequestBody: {}", ioe, "grant_type=password, username="+moveItConfig.getUsername()+", password = ******");	      
	      throw new InternalServiceException(ioe.getMessage());
		}
		
		return getMoveItTokenResponse;
	}
	
	/**
	 * This method calls MoveIT for uploading PDFs to the PDI folder.
	 * @throws JsonProcessingException, ConflictException, NotFoundException 
	 * @throws JsonMappingException 
	 */
	@Deprecated
	public UploadPDFToMoveItFolderResponse uploadPDFtoMoveItFolder(File pdfFile, String fileName) throws JsonMappingException, JsonProcessingException, ConflictException, NotFoundException
	{
		GetMoveItTokenResponse getMoveItTokenResponse = this.getAccessToken();
		ObjectMapper objectMapper = new ObjectMapper();
		LOG.info("Start - uploadPDFtoMoveItFolder for fileName: "+fileName);
		//First step is to check if a file by this fileName already exists
		String responseJSON = "";
		UploadPDFToMoveItFolderResponse uploadPDFToMoveItFolderResponse = new UploadPDFToMoveItFolderResponse();

		MultipartBodyBuilder builder = new MultipartBodyBuilder();
		builder.part("file", new FileSystemResource(pdfFile));

		traceRequest(moveItConfig.getServiceBaseUri() + moveItConfig.getFoldersUri()+"/"+moveItConfig.getPdiFolderId()+"/files", "POST", "file="+fileName);
		responseJSON = webClient.post()
            .uri(moveItConfig.getFoldersUri()+"/"+moveItConfig.getPdiFolderId()+"/files")  
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .header("Authorization", "Bearer " + getMoveItTokenResponse.getAccess_token())
            .body(BodyInserters.fromMultipartData(builder.build()))
            .retrieve()
            .onStatus(
                    HttpStatus.NOT_FOUND::equals,
            	    response -> response.bodyToMono(String.class).map(body -> new NotFoundException(getErrorResponse(body)))
            		)
            .onStatus(
                    HttpStatus.CONFLICT::equals,
            	    response -> response.bodyToMono(String.class).map(body -> new ConflictException(getErrorResponse(body), CONFLICT_MESSAGE))
            		)
            .bodyToMono(String.class)
            .timeout(Duration.ofSeconds(serviceTimeout))                
            .block();
					
		uploadPDFToMoveItFolderResponse = objectMapper.readValue(responseJSON, UploadPDFToMoveItFolderResponse.class);
		LOG.info("MoveIT Response: "+ uploadPDFToMoveItFolderResponse.toString());
		LOG.info("End - uploadPDFtoMoveItFolder");
		return uploadPDFToMoveItFolderResponse;
	}
	
	public UploadPDFToMoveItFolderResponse uploadPDFByteArraytoMoveItFolder(byte[] pdfByteArray, String fileName) throws JsonMappingException, JsonProcessingException, ConflictException, NotFoundException
	{
		GetMoveItTokenResponse getMoveItTokenResponse = this.getAccessToken();
		LOG.info("Start - uploadPDFtoMoveItFolder for fileName: "+fileName);
		LOG.info("Checking if file exists in MOVEit with fileName: "+fileName);
		GetFileMoveItResponse getResponse = getFileByName(getMoveItTokenResponse.getAccess_token(), fileName);
		UploadPDFToMoveItFolderResponse uploadPDFToMoveItFolderResponse = new UploadPDFToMoveItFolderResponse();
		
		if (getResponse.getPaging().getTotalItems() > 0)
		{
			LOG.info("Found file by this name, no action needed.");
			//deleteFileById(getMoveItTokenResponse.getAccess_token(), getResponse.getItems().get(0).getId());
		}
		else
		{
			String responseJSON = "";			
			ObjectMapper objectMapper = new ObjectMapper();
			MultipartBodyBuilder builder = new MultipartBodyBuilder();
			builder.part("file", new ByteArrayResource(pdfByteArray) {
	            @Override
	            public String getFilename() {
	                return fileName;
	            }
	        }, MediaType.parseMediaType(MimeConstants.MIME_PDF));

			traceRequest(moveItConfig.getServiceBaseUri() + moveItConfig.getFoldersUri()+"/"+moveItConfig.getPdiFolderId()+"/files", "POST", "file="+fileName);
			responseJSON = webClient.post()
	            .uri(moveItConfig.getFoldersUri()+"/"+moveItConfig.getPdiFolderId()+"/files")  
	            .contentType(MediaType.MULTIPART_FORM_DATA)
	            .header("Authorization", "Bearer " + getMoveItTokenResponse.getAccess_token())
	            .body(BodyInserters.fromMultipartData(builder.build()))
	            .retrieve()
	            .onStatus(
	                    HttpStatus.NOT_FOUND::equals,
	            	    response -> response.bodyToMono(String.class).map(body -> new NotFoundException(getErrorResponse(body)))
	            		)
	            .onStatus(
	                    HttpStatus.CONFLICT::equals,
	            	    response -> response.bodyToMono(String.class).map(body -> new ConflictException(getErrorResponse(body), CONFLICT_MESSAGE))
	            		)
	            .bodyToMono(String.class)
	            .timeout(Duration.ofSeconds(serviceTimeout))                
	            .block();
						
			uploadPDFToMoveItFolderResponse = objectMapper.readValue(responseJSON, UploadPDFToMoveItFolderResponse.class);
			LOG.info("MoveIT Response: "+ uploadPDFToMoveItFolderResponse.toString());			
		}
		LOG.info("End - uploadPDFtoMoveItFolder");
		return uploadPDFToMoveItFolderResponse;
	}
	
	private GetFileMoveItResponse getFileByName(String accessToken, String fileName) throws JsonMappingException, JsonProcessingException, ConflictException, NotFoundException
	{
		LOG.info("Start - checkIfFileExistByName for fileName: "+fileName);		
		
		String responseJSON = "";		
		ObjectMapper objectMapper = new ObjectMapper();		

		traceRequest(moveItConfig.getServiceBaseUri() + moveItConfig.getFoldersUri()+"/"+moveItConfig.getPdiFolderId()+"/files", "GET", "file="+fileName);
		responseJSON = webClient.get()
            .uri(moveItConfig.getFoldersUri()+"/"+moveItConfig.getPdiFolderId()+"/files?name="+fileName)  
            .header("Authorization", "Bearer " + accessToken)            
            .retrieve()
            .onStatus(
                    HttpStatus.NOT_FOUND::equals,
            	    response -> response.bodyToMono(String.class).map(body -> new NotFoundException(getErrorResponse(body)))
            		)
            .onStatus(
                    HttpStatus.CONFLICT::equals,
            	    response -> response.bodyToMono(String.class).map(body -> new ConflictException(getErrorResponse(body), CONFLICT_MESSAGE))
            		)
            .bodyToMono(String.class)
            .timeout(Duration.ofSeconds(serviceTimeout))                
            .block();
		LOG.info("MoveIt JSON Response: "+responseJSON);			
		GetFileMoveItResponse getFileMoveItResponse = objectMapper.readValue(responseJSON, GetFileMoveItResponse.class);
		LOG.info("MoveIT Get File Response: "+ getFileMoveItResponse.toString());
		return getFileMoveItResponse;
	}
	
	@SuppressWarnings("unused")
	private void deleteFileById(String accessToken, String fileId) throws JsonMappingException, JsonProcessingException, ConflictException, NotFoundException
	{
		//Need to not attempt to get response with No content
		LOG.info("Start - deleteFileById for fileId: "+fileId);
		traceRequest(moveItConfig.getServiceBaseUri() + moveItConfig.getFilesUri()+"/"+fileId, "DELETE", "");
		ResponseEntity<Void> response = webClient.delete()
            .uri(moveItConfig.getFilesUri()+"/"+fileId)  
            .header("Authorization", "Bearer " + accessToken)            
            .retrieve()        
            .toBodilessEntity()
            .timeout(Duration.ofSeconds(serviceTimeout))                
            .block();
			
		if (response != null && response.getStatusCode().is2xxSuccessful()) {
		    LOG.info("MoveIT Delete File Status Code: "+ response.getStatusCode());		
		} else {
		    LOG.error("Could not delete file.");
		    throw new NotFoundException(getErrorResponse("Error when attempting to delete file from MOVEit server."));
		}
	}

	@PostConstruct
	private void getWebClientForMoveIT() throws SSLException
	{
		LOG.info("Creating WebClient for MoveIT");			
		SslContext context = SslContextBuilder.forClient()
			    .trustManager(InsecureTrustManagerFactory.INSTANCE)
			    .build();

		ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
														.evictInBackground(Duration.ofSeconds(300)).build();

		HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));
		    		
		webClient = WebClient.builder()
	        .baseUrl(moveItConfig.getServiceBaseUri())
	        .clientConnector(new ReactorClientHttpConnector(httpClient))
	        .codecs(codecs -> codecs
	                .defaultCodecs()
	                .maxInMemorySize(1000 * 1024))
	        .build();
	} 
 
	 private ErrorResponse getErrorResponse(String requestBody)
	 {
		 try
		 {
		 	//Something went wrong with the transaction
			ErrorResponse errorResponse = new ErrorResponse();
			List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
			ErrorCauses errorCause = new ErrorCauses();
			ObjectMapper objectMapper = new ObjectMapper();
			MoveItErrorResponse response = objectMapper.readValue(requestBody, MoveItErrorResponse.class);				
			errorCause.setErrorSummary(response.getDetail());
			errorCauses.add(errorCause);
			errorResponse.setErrorCauses(errorCauses);
			errorResponse.setErrorCode(Long.toString(response.getErrorCode()));
			errorResponse.setErrorSummary(response.getTitle());
			return errorResponse;
		 } catch (JSONException | IOException  e) {
			 	LOG.error("Service Error throw exception", e.getMessage());
	            e.printStackTrace();
	            throw new InternalServiceException(e.getMessage());
		} 
	 }
	
}
