/**
 *
 */
package com.jlg.machine.controllers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jlg.inspection.dto.ModelResponse;
import com.jlg.inspection.dto.PartsManual;
import com.jlg.inspection.repository.PartsManualRepository;
import com.jlg.machine.MachineConstants;
import com.jlg.machine.dto.SimpleErrorList;
import com.jlg.machine.exceptions.ValidationException;
import com.jlg.machine.services.PartsManualUploadService;
import com.jlg.machine.services.RedisService;

/**
 * @author jhines
 * <p>
 * Controller for getting parts manual details
 */
@RestController
public class PartsManualExternalController extends BaseController {

  private static final Logger LOG = LoggerFactory.getLogger(PartsManualExternalController.class);
  private static final List<String> ALLOWED_BRAND_VALUES = Arrays.asList("JLG", "HINOWA", "AUSA");

  @Autowired
  PartsManualRepository partsManualRepository;
  @Autowired
  PartsManualUploadService partsManualUploadService;
  
  @Autowired
  RedisService redisService;

  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
  @GetMapping(API_VERSION_1 + "/search/part/manual")
  public PartsManual getPartsManualBySerialNumber(@RequestParam String serialNumber) {
    LOG.info("getPartsManualBySerialNumber");
    Optional<PartsManual> partsManualOptional = partsManualRepository.findById(serialNumber);
    PartsManual partsManual;
    if (partsManualOptional.isPresent()) {
      partsManual = partsManualOptional.get();
    } else {
      // Manual not found by serial number
      LOG.warn("Manual was not found for serialNumber: " + serialNumber);
      partsManual = new PartsManual("", "", "", "");
    }
    return partsManual;
  }
  
  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
  @GetMapping(API_VERSION_1 + "/search/part/manual/brand/{brand}")
  public List<PartsManual> getPartsManualByBrand(@PathVariable("brand") String brand) {
    LOG.info("getPartsManualByBrand");
    if (ALLOWED_BRAND_VALUES.contains(brand))
    {
    	return partsManualRepository.brandSearchDesc(brand);
    }
    else
    {
    	String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(19), brand);
    	throw new ValidationException(message, MachineConstants.INSPECTION_SERVICE);
    }
    
  }

  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
  @PostMapping(value = API_VERSION_1+ "/upload/part/manual", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<SimpleErrorList> formPostUpload(@RequestParam("file") MultipartFile file) {
	var errorList = new SimpleErrorList();  
    try {
      Workbook workbook = new XSSFWorkbook(file.getInputStream());
      errorList = partsManualUploadService.executeExcelFileSQLInserts(workbook, file.getOriginalFilename());
      if (errorList.getErrors().size() == 0) 
      {
    	errorList.setMessage("The Excel was uploaded successfully.");  
    	return new ResponseEntity<>(errorList, HttpStatus.OK);
      }else {
    	errorList.setMessage("The Excel was not uploaded. Please correct the errors.");  
      	return new ResponseEntity<>(errorList, HttpStatus.BAD_REQUEST);  
      }      
    } catch (Exception e) {
      e.printStackTrace();
      LOG.error(e.getMessage());
      errorList.setMessage("The Excel was not uploaded due to: "+e.getLocalizedMessage());  
      return new ResponseEntity<>(errorList, HttpStatus.BAD_REQUEST);
    }
  }
  
  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.AUSA_GROUP_ROLE})
  @PostMapping(value = API_VERSION_1 + "/upsert/part/manual", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<SimpleErrorList> upsertPartManuals(@Valid @RequestBody List<PartsManual> partManuals) {
    var errorList = new SimpleErrorList();
    try {
      partsManualRepository.saveAll(partManuals);
      errorList.setMessage("All Part Manuals were uploaded successfully.");
      return new ResponseEntity<>(errorList, HttpStatus.OK);
    } catch (Exception e) {
      e.printStackTrace();
      LOG.error(e.getMessage());
      errorList.setMessage("There was a problem during the upsert of Part Manuals due to: " + e.getLocalizedMessage());
      return new ResponseEntity<>(errorList, HttpStatus.BAD_REQUEST);
    }
  }

  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.SHIPPENSBURG_GROUP_ROLE})
  @GetMapping(API_VERSION_1 + "/search/model/{model}") 
  public ModelResponse getPublicationModelBySearchModel(@PathVariable String model) 
  {
    LOG.info("getPublicationModelBySearchModel - model = " + model);
    String publicationModel = redisService.searchJlgModelLookupFromRedis(model);
    return new ModelResponse(publicationModel);
  }
  
  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.SHIPPENSBURG_GROUP_ROLE})
  @GetMapping(API_VERSION_1 + "/search/model/all") 
  public Map<String, String> getAllJLGModels() 
  {
    LOG.info("getAllJLGModels");
    return redisService.getJlgModelsFromRedis();
  }
}
