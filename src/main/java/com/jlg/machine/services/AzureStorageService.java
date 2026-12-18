package com.jlg.machine.services;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.azure.core.util.BinaryData;
import com.azure.core.util.Context;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobContainerClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.models.BlobProperties;
import com.azure.storage.blob.models.BlobRequestConditions;
import com.azure.storage.blob.models.BlobStorageException;
import com.azure.storage.blob.options.BlobParallelUploadOptions;
import com.jlg.inspection.dto.GetInspectionImageDTO;
import com.jlg.inspection.dto.GetInspectionPDF;
import com.jlg.machine.MachineConstants;
import com.jlg.machine.exceptions.ErrorCode;
import com.jlg.machine.exceptions.ErrorMessage;
import com.jlg.machine.exceptions.NotFoundException;
import com.jlg.machine.exceptions.ServiceException;
import com.jlg.machine.exceptions.ValidationException;

@Service
public class AzureStorageService {

	private static Logger LOG = LoggerFactory.getLogger(AzureStorageService.class);
	private static final String BASE_CONTAINER = "inspections";
	  
	@Autowired MessageSource messageSource;
	
	@Value("${azure.storage.endpoint}")
	private String storageEndpoint;
	@Value("${azure.storage.connection.string}")
	private String storageConnectionString;
	@Value("${azure.storage.name}")
	private String storageName;
	@Value("${azure.storage.key}")
	private String storageKey;
	
	public GetInspectionImageDTO getInspectionFileFromAZStorage(String fileName, String inspectionId, String inspection_item_detail_id) {
		LOG.info("Calling getInspectionFileFromAZStorage - FileName: {} InspectionId: {} InspectionItemDetailId: {}", fileName, inspectionId, inspection_item_detail_id);
		try 
		{
	      BlobContainerClient blobContainerClient = new BlobContainerClientBuilder()
	    		  .endpoint(storageEndpoint)
	    		  .connectionString(storageConnectionString)
	    		  .containerName(BASE_CONTAINER + "/" + inspectionId +"/"+inspection_item_detail_id)
	    		  .buildClient();
	      BlobClient blobClient = blobContainerClient.getBlobClient(fileName);
	      ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	      var exists = blobClient.exists();
	      if (!exists) { throw new NotFoundException("No image file found by the name of: "+fileName); }
	      blobClient.downloadStream(outputStream);
	      ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());
	      // Get file extension from Metadata
	      BlobProperties properties = blobClient.getProperties();
	      return new GetInspectionImageDTO(resource.getByteArray(), properties.getContentType());
		} 
		catch (Exception e) 
		{
	      e.printStackTrace();
	      LOG.error("Download File from Storage Account Error: {} FileName: {} InspectionItemDetailId: {}", e.getMessage(), fileName, inspection_item_detail_id);
	      throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, "Storage Controller","Error Downloading File", "", getErrors("InspectionId: "+ inspectionId+ ". fileName: "+ fileName+". inspection_item_detail_id = "+inspection_item_detail_id+". "+e.getMessage())));
	    }
	}
	
	public String uploadFileToAZStorage(MultipartFile file, String inspectionId, String inspection_item_detail_id) 
	{
		LOG.info("Calling uploadFileToAZStorage");
		
		String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        
        if (!MachineConstants.STORAGE_FILE_TYPES.containsKey(extension)) {
          throw new ValidationException("Error calling File Upload: The file type is not allowed. Allowed types are: png, jpg, jpeg, gif, pdf, txt, csv, xlsx, docx, ppt.", MachineConstants.STORAGE_SERVICE);
        }

        try {
          BlobContainerClient blobContainerClient = new BlobContainerClientBuilder()
        		  .endpoint(storageEndpoint)
        		  .connectionString(storageConnectionString)
        		  .containerName(BASE_CONTAINER + "/" + inspectionId +"/"+inspection_item_detail_id)
        		  .buildClient();
          String blobName = file.getOriginalFilename();
          BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
          var blobHttpHeaders = new BlobHttpHeaders().setContentType(file.getContentType());
          BlobParallelUploadOptions options = new BlobParallelUploadOptions(BinaryData.fromBytes(file.getBytes())).setRequestConditions(new BlobRequestConditions()).setHeaders(blobHttpHeaders);
          blobClient.uploadWithResponse(options, null, Context.NONE);
          LOG.info("File was uploaded successfully");
          return file.getOriginalFilename();

        } catch (UnsupportedOperationException error) {
          LOG.error("Failure while setting metadata. "+ error.getMessage());
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - UnsupportedOperationException", "", getErrors(error.getMessage())));  
        } catch (BlobStorageException bse) {
          LOG.error("Storage Upload Failure. "+ bse.getMessage());
          String errorText = "Storage Upload Failure.";
          if (bse.getMessage().subSequence(12, 15).equals("409")) {
            errorText = "Upload File to Storage Account Error: This file name already exist.";
          }
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - BlobStorageException", "", getErrors(errorText)));
        } catch (Exception e) {
          LOG.error("Upload File to Storage Account Error: {}", e.getMessage());
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - General Exception", "", getErrors(e.getMessage())));
        }
	}
	
	public String uploadPDFFileToAZStorage(File pdfFile, String inspectionId) {
		LOG.info("Calling uploadPDFFileToAZStorage");
        try {
          BlobContainerClient blobContainerClient = new BlobContainerClientBuilder()
        		  .endpoint(storageEndpoint)
        		  .connectionString(storageConnectionString)
        		  .containerName(BASE_CONTAINER + "/" + inspectionId +"/pdf")
        		  .buildClient();
          String blobName = pdfFile.getName();
          BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
          var blobHttpHeaders = new BlobHttpHeaders().setContentType("application/pdf");
          BlobParallelUploadOptions options = new BlobParallelUploadOptions(BinaryData.fromBytes(FileUtils.readFileToByteArray(pdfFile))).setRequestConditions(new BlobRequestConditions()).setHeaders(blobHttpHeaders);
          blobClient.uploadWithResponse(options, null, Context.NONE);
          LOG.info("File was uploaded successfully");
          return pdfFile.getName();

        } catch (UnsupportedOperationException error) {
          LOG.error("Failure while setting metadata. "+ error.getMessage());
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - UnsupportedOperationException", "", getErrors(error.getMessage())));  
        } catch (BlobStorageException bse) {
          LOG.error("Storage Upload Failure. "+ bse.getMessage());
          String errorText = "Storage Upload Failure.";
          if (bse.getMessage().subSequence(12, 15).equals("409")) {
            errorText = "Upload File to Storage Account Error: This file name already exist.";
          }
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - BlobStorageException", "", getErrors(errorText)));
        } catch (Exception e) {
          LOG.error("Upload File to Storage Account Error: {}", e.getMessage());
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - General Exception", "", getErrors(e.getMessage())));
        }
		
	}
	
	public String uploadPDFByteArrayToAZStorage(String fileName, byte[] byteArray, String inspectionId) {
		LOG.info("Calling uploadPDFFileToAZStorage");
        try {
          BlobContainerClient blobContainerClient = new BlobContainerClientBuilder()
        		  .endpoint(storageEndpoint)
        		  .connectionString(storageConnectionString)
        		  .containerName(BASE_CONTAINER + "/" + inspectionId +"/pdf")
        		  .buildClient();
          String blobName = fileName;
          BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
          var blobHttpHeaders = new BlobHttpHeaders().setContentType("application/pdf");
          BlobParallelUploadOptions options = new BlobParallelUploadOptions(BinaryData.fromBytes(byteArray)).setRequestConditions(new BlobRequestConditions()).setHeaders(blobHttpHeaders);
          blobClient.uploadWithResponse(options, null, Context.NONE);
          LOG.info("File was uploaded successfully");
          return fileName;

        } catch (UnsupportedOperationException error) {
          LOG.error("Failure while setting metadata. "+ error.getMessage());
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - UnsupportedOperationException", "", getErrors(error.getMessage())));  
        } catch (BlobStorageException bse) {
          LOG.error("Storage Upload Failure. "+ bse.getMessage());
          String errorText = "Storage Upload Failure.";
          if (bse.getMessage().subSequence(12, 15).equals("409")) {
            errorText = "Upload File to Storage Account Error: This file name already exist.";
          }
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - BlobStorageException", "", getErrors(errorText)));
        } catch (Exception e) {
          LOG.error("Upload File to Storage Account Error: {}", e.getMessage());
          throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, MachineConstants.STORAGE_SERVICE,"Error Uploading File - General Exception", "", getErrors(e.getMessage())));
        }
		
	}
	
	public GetInspectionPDF getInspectionPDFFromAZStorage(String fileName, String inspectionId) {
		LOG.info("Calling getInspectionPDFFromAZStorage");
		try {
		      BlobContainerClient blobContainerClient = new BlobContainerClientBuilder()
		    		  .endpoint(storageEndpoint)
		    		  .connectionString(storageConnectionString)
		    		  .containerName(BASE_CONTAINER + "/" + inspectionId +"/pdf")
		    		  .buildClient();
		      BlobClient blobClient = blobContainerClient.getBlobClient(fileName);
		      ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		      var exists = blobClient.exists();
		      if (!exists) { throw new NotFoundException("No image file found by the name of: "+fileName); }
		      blobClient.downloadStream(outputStream);
		      ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());
		      // Get file extension from Metadata
		      BlobProperties properties = blobClient.getProperties();
		      return new GetInspectionPDF(resource.getByteArray(), properties.getContentType());
		    } catch (Exception e) {
		      LOG.error("Download File from Storage Account Error: {}", e.getMessage());
		      throw new ServiceException(new ErrorMessage(500, MachineConstants.APP_NAME, "Storage Controller","Error Downloading File", "", getErrors(e.getMessage())));
		    }
	}
	
	private List<ErrorCode> getErrors(String message){
		List<ErrorCode> errors = new ArrayList<ErrorCode>();
		ErrorCode errorCode = new ErrorCode(null, getMessage(message));
		errors.add(errorCode);
		return errors;
		
	}
	
	private String getMessage(String code){
		if(StringUtils.isBlank(code)) return null;
		String msg = messageSource.getMessage(code, null, code, Locale.getDefault());
		return msg;
	}
}
