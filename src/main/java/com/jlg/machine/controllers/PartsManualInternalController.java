package com.jlg.machine.controllers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.FileCopyUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jlg.inspection.dto.PartsManual;
import com.jlg.inspection.repository.ModelLookUpRepository;
import com.jlg.inspection.repository.PartsManualRepository;
import com.jlg.machine.dto.LoginPartsManual;
import com.jlg.machine.dto.SearchJLGModel;
import com.jlg.machine.dto.SearchPartsManual;
import com.jlg.machine.dto.SimpleErrorList;
import com.jlg.machine.services.AzureSqlService;
import com.jlg.machine.services.PartsManualUploadService;
import com.jlg.machine.services.UamService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/manuals")
public class PartsManualInternalController {
	
	private static final Logger LOG = LoggerFactory.getLogger(PartsManualInternalController.class);
	
	private static final String REDIRECT = "redirect:/manuals/";
	private static final String REDIRECT_LOGIN = "redirect:/manuals/login";
	private static final String SERIAL_PARTS_MANUAL = "serial-parts-manual";
	@Autowired PartsManualRepository partsManualRepository;
	@Autowired PartsManualUploadService partsManualUploadService;
	@Autowired ModelLookUpRepository modelRepository;
	@Autowired AzureSqlService sqlService;
	@Autowired UamService uamService;
	
	@Value("#{'${service-config.appAuthzUsers}'.split(',')}") 
	private List<String> authzUsers;
	
	@GetMapping("/welcome")
    public String goToIndex(PartsManual partsManual, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		return checkToken(token, "welcome");
    }
	
	@GetMapping("/manage")
    public String goToAddManualSerial(PartsManual partsManual, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		return checkToken(token, "manage");
    }
	
	@GetMapping("/manage/edit/{serialNumber}")
    public String showUpdateForm(@PathVariable("serialNumber") String serialNumber, Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token ) {
        PartsManual partManual = partsManualRepository.findById(serialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid serial number" + serialNumber));
        model.addAttribute("partsManual", partManual);
        return checkToken(token, "manage");
    }
	
	@PostMapping("/manage")
    public String formPostAddManualSerial(@Valid PartsManual partsManual, BindingResult result, Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		if (result.hasFieldErrors("serial_number") || result.hasFieldErrors("model") || result.hasFieldErrors("manual") || result.hasFieldErrors("brand_code")) {
			model.addAttribute("message", "Failed");
        	model.addAttribute("alertClass", "alert-danger");
        	return checkToken(token, "manage");
        } else {
        	partsManualRepository.save(partsManual);
        	model.addAttribute("message", "Update was Successful");
        	model.addAttribute("alertClass", "alert-success");
        	return checkToken(token, "manage");
        }
    }
	
	@GetMapping("/search/manual")
    public String goToSearchManualSerial(Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		model.addAttribute("partsManual", partsManualRepository.findSerialNumberDesc());
		model.addAttribute("searchPartsManual", new SearchPartsManual());
		return checkToken(token, "search-manual");
    }
	
	@PostMapping("/search/manual")
    public String formPostSearchManualSerial(@Valid SearchPartsManual searchPartsManual, BindingResult result, Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		//result.hasFieldErrors("serialNumber")
		if (StringUtils.isBlank(searchPartsManual.getSerialNumber()) && StringUtils.isBlank(searchPartsManual.getModel()) && StringUtils.isBlank(searchPartsManual.getManual()) && StringUtils.isBlank(searchPartsManual.getBrand())) {
			model.addAttribute("message", "Please enter a value for at least one of the fields.");
        	model.addAttribute("alertClass", "alert-danger");
			return checkToken(token, "search-manual");
        } else {
        	model.addAttribute("partsManual", sqlService.getPartsSerialSearch(searchPartsManual.getSerialNumber(), searchPartsManual.getModel(), searchPartsManual.getManual(), searchPartsManual.getBrand()));
        	model.addAttribute("searchedSerialNumber", searchPartsManual.getSerialNumber());
        	model.addAttribute("searchedModel", searchPartsManual.getModel());
        	model.addAttribute("searchedManual", searchPartsManual.getManual());
        	model.addAttribute("searchedBrand", searchPartsManual.getBrand());
        	return checkToken(token, "search-manual");
        }
    }
	
	@GetMapping("/search/manual/download")
    public ResponseEntity<ByteArrayResource> goToSearchManualSerial(@RequestParam String searchedSerialNumber, @RequestParam String searchedModel, @RequestParam String searchedManual, @RequestParam String searchedBrand, Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) throws IOException {
		
		byte[] excelBytes = generateExcelForPartSerialSearch(searchedSerialNumber, searchedModel, searchedManual, searchedBrand);

		SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yy-HH:mm:ss");
        String formattedTimestamp = sdf.format(new Date());
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "JLG_SN_MANUAL_Export_"+formattedTimestamp+".xlsx");

        ByteArrayResource resource = new ByteArrayResource(excelBytes);

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }
	
	@GetMapping("/upload/template/download")
    public ResponseEntity<ByteArrayResource> goToGetExcelTemplate(@CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) throws IOException {
		
		ClassPathResource classPathResource = new ClassPathResource("SN_MANUAL_Template.xlsx");
		byte[] excelBytes = FileCopyUtils.copyToByteArray(classPathResource.getInputStream());
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "SN_MANUAL_Template.xlsx");

        ByteArrayResource resource = new ByteArrayResource(excelBytes);

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }
	
	@GetMapping("/search/model")
    public String goToSearchModel(Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		model.addAttribute("jlgModels", modelRepository.findAll()); //findTopTenXADesc());
		model.addAttribute("searchJLGModel", new SearchJLGModel());
		return checkToken(token, "search-model");
    }
	
	@PostMapping("/search/model")
    public String formPostSearchModel(@Valid SearchJLGModel searchJLGModel, BindingResult result, Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		//result.hasFieldErrors("serialNumber")
		if (StringUtils.isBlank(searchJLGModel.getXaModel())) {
			model.addAttribute("message", "Please enter a value for XA Model.");
        	model.addAttribute("alertClass", "alert-danger");
			return checkToken(token, "search-model");
        } else {
        	model.addAttribute("jlgModels", modelRepository.searchXaModelDesc(searchJLGModel.getXaModel()+"%"));
        	return checkToken(token, "search-model");
        }
    }
	
	/*
	@GetMapping("/delete/{serialNumber}")
    public String deleteCandidate(@PathVariable("serialNumber") String serialNumber, Model model) {
		PartsManual partManual = partsManualRepository.findById(serialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid serial number" + serialNumber));
		partsManualRepository.delete(partManual);
		model.addAttribute("message", "Parts Manual entry was deleted.");
    	model.addAttribute("alertClass", "alert-success");
    	model.addAttribute("partsManual", partsManualRepository.findSerialNumberDesc());
        return "search-manual-serial-number";
    }		
	*/
	@GetMapping("/upload") 
	public String goToUpload(@CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		return checkToken(token, "upload");
    }
	
	@PostMapping("/upload") 
	public String formPostUpload(Model model, @RequestParam("file") MultipartFile file, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) throws IOException {
		LOG.info("Got to upload Post. File Name: " + file.getOriginalFilename());
		Workbook workbook = new XSSFWorkbook(file.getInputStream());
		LOG.info("workbook has been instaniated.");
		SimpleErrorList errorList = partsManualUploadService.executeExcelFileSQLInserts(workbook, file.getOriginalFilename());        
        if (errorList.getErrors().size() == 0)
        {
        	model.addAttribute("message", "Uploaded Excel was Successful");
        	model.addAttribute("alertClass", "alert-success");
        }else {
        	model.addAttribute("message", "The Excel failed to upload. Please correct the error(s) and try again.");
        	model.addAttribute("alertClass", "alert-danger");
        	model.addAttribute("uploadErrors", errorList.getErrors());
        }
        return checkToken(token, "upload");
    }
    
	@GetMapping("/login")
    public String goToLogin(Model model, @CookieValue(value = SERIAL_PARTS_MANUAL, defaultValue = "N") String token) {
		model.addAttribute("loginPartsManual", new LoginPartsManual());
        return "login";
    }
	
	@PostMapping("/login")
    public String formPostLogin(@Valid LoginPartsManual loginPartsManual, BindingResult result, Model model, HttpServletResponse response) {
		if (result.hasFieldErrors("username") || result.hasFieldErrors("password")) {			
            return "login";
        } else {
        	String token = "";
        	try {
        		if(isUserAuthorized(loginPartsManual.getUsername())) 
        		{
        			token = uamService.authenticate(loginPartsManual.getUsername(), loginPartsManual.getPassword());
        		}
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
        	
        	if (StringUtils.isNotBlank(token)) 
        	{
        		Cookie cookie = new Cookie(SERIAL_PARTS_MANUAL, token);
    	        cookie.setPath("/");
    	        response.addCookie(cookie);
        		return REDIRECT+"welcome";
        	}else {
        		model.addAttribute("message", "Login Failed. Please provide correct credentials and confirm your account is authorized to access this application.");
            	model.addAttribute("alertClass", "alert-danger");
            	return "login";
        	}
        	
        }
    }
	
	@GetMapping("/signout")
    public String signOutGoToLogin(HttpServletResponse response) {	
		Cookie cookie = new Cookie(SERIAL_PARTS_MANUAL, null);
	    cookie.setMaxAge(0);
	    cookie.setPath("/");
	    response.addCookie(cookie);
        return REDIRECT_LOGIN;
    }
	
	private synchronized String checkToken(String token, String destination) {
		try {
			boolean isTokenValid = uamService.verifyToken(token);
			if (isTokenValid)
			{
				return destination;
			}else {
				return REDIRECT_LOGIN;
			}	
		} catch (JsonProcessingException e) {			
			e.printStackTrace();
			return REDIRECT_LOGIN;
		}
	}
	
	private boolean isUserAuthorized(String username)
	{
		boolean isUserAuthorized = false;
		for (String authzUsername : authzUsers)
		{
			if(authzUsername.equals(username)) 
			{
				isUserAuthorized = true;
				break;
			}
		}
		return isUserAuthorized;
	}
	
	private byte[] generateExcelForPartSerialSearch(String serialNumber, String model, String manual, String brand) throws IOException 
	{
		List<PartsManual> partManuals = sqlService.getPartsSerialSearch(serialNumber, model, manual, brand);
		Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        // Create header row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Serial Number");
        headerRow.createCell(1).setCellValue("Model");
        headerRow.createCell(2).setCellValue("Manual");
        headerRow.createCell(3).setCellValue("Brand");

        int rowCounter = 1;
        for (PartsManual partsManual : partManuals) 
        {
        	Row dataRow = sheet.createRow(rowCounter);
        	dataRow.createCell(0).setCellValue(partsManual.getSerial_number());
        	dataRow.createCell(1).setCellValue(partsManual.getModel());
        	dataRow.createCell(2).setCellValue(partsManual.getManual());
        	dataRow.createCell(3).setCellValue(partsManual.getBrand_code());
            rowCounter++;
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
	}
}
