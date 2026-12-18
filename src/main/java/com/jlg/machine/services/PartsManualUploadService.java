package com.jlg.machine.services;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.util.StopWatch;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jlg.inspection.dto.PartsManual;
import com.jlg.inspection.repository.PartsManualRepository;
import com.jlg.machine.dto.SimpleErrorList;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.util.EmailUtilCore;

@Service
public class PartsManualUploadService {

  private static final Logger LOG = LoggerFactory.getLogger(PartsManualUploadService.class);
  private static final String PARSE_EXCEL_ERROR_MESSAGE = "Error on row: %s Error: %s";
 // private static final String SQL_UPDATE = "UPDATE [manuals].[parts_manual_serial_number_look_up] SET [manual] = '%s', [model] = '%s' WHERE [serial_number] = '%s';";

  @Autowired
  AzureSqlService sqlService;
  @Autowired
  PartsManualRepository partsManualRepository;
  @Autowired
  PlatformTransactionManager transactionManager;
  @Autowired
  EmailUtilCore emailUtil;

  @Value("${spring.datasource.url}")
  private String datasourceUrl;

  public SimpleErrorList executeExcelFileSQLInserts(Workbook workbook, String fileName) {
    LOG.info("Started Excel File SQL Inserts");
    StopWatch watch = new StopWatch();
    watch.start();
    List<PartsManual> partsManualList;
    var errorList = new SimpleErrorList();
    
    try {
      partsManualList = parseExcelIntoList(workbook, errorList);
      LOG.info("Parse Excel into Obj successfully.");
      if (errorList.getErrors().size() > 0)
      {
    	  emailUtil.sendPartsManualEmail(fileName, errorList);
      }else {
	      var fullBatchQueries = new ArrayList<String>();
	      var beginTransactionTemplate = """
	          SET XACT_ABORT ON
	          SET NOCOUNT ON
	          DECLARE @PartsManualsTVP AS [manuals].[PartsManualType]
	          BEGIN TRANSACTION
	          """;
	      var insertTemplate = "INSERT INTO @PartsManualsTVP ([serial_number], [model], [manual], [brand_code]) VALUES (?,?,?,?)\n";
	      var endTransactionTemplate = """
	          COMMIT TRANSACTION
	          EXECUTE [manuals].[UpsertPartsManuals] @PartsManualsTVP
	          """;
	
	      var batchSize = 500;
	      var fullBatchCount = partsManualList.size() / batchSize;
	      var finalBatchSize = partsManualList.size() % batchSize;
	
	      for (int i = 0; i < fullBatchCount; i++) {
	        var query =
	            beginTransactionTemplate + insertTemplate.repeat(batchSize) + endTransactionTemplate;
	        fullBatchQueries.add(query);
	      }
	
	      var finalBatchQuery =
	          beginTransactionTemplate + insertTemplate.repeat(finalBatchSize) + endTransactionTemplate;
	
	      Connection conn = null;
	      PreparedStatement stmt = null;
	
	      var startIndex = 0;
	      var endIndex = 0;
	      
	      try {
	        conn = DriverManager.getConnection(datasourceUrl);
	        for (int i = 0; i < fullBatchQueries.size(); i++) {
	          stmt = conn.prepareStatement(fullBatchQueries.get(i));
	          var paramIndex = 1;
	
	          startIndex = i * batchSize;
	          endIndex = (i * batchSize) + batchSize;
	          var excelStartingRow = startIndex + 2;
	          var excelEndingRow = endIndex + 1;
	
	          for (int j = startIndex; j < endIndex; j++) {
	            var partsManual = partsManualList.get(j);
	            stmt.setString(paramIndex++, partsManual.getSerial_number());
	            stmt.setString(paramIndex++, partsManual.getModel());
	            stmt.setString(paramIndex++, partsManual.getManual());
	            stmt.setString(paramIndex++, partsManual.getBrand_code());
	          }
	
	          try {
	            stmt.execute();
	            stmt.close();
	            LOG.info("Successfully upserted rows: " + excelStartingRow + "-" + excelEndingRow);
	          } catch (Exception e) {
	            stmt.close();
	            var errorMessage =
	                "Failed upserting rows: " + excelStartingRow + "-" + excelEndingRow + " Exception: "
	                    + e.getMessage();
	            LOG.error(errorMessage);
	            errorList.getErrors().add(errorMessage);
	          }
	        }
	
	        stmt = conn.prepareStatement(finalBatchQuery);
	        var paramIndex = 1;
	
	        startIndex = fullBatchQueries.size() * batchSize;
	        endIndex = (fullBatchQueries.size() * batchSize) + finalBatchSize;
	        var excelStartingRow = startIndex + 2;
	        var excelEndingRow = endIndex + 1;
	        
	
	        for (int i = startIndex; i < endIndex; i++) {
	          var partsManual = partsManualList.get(i);
	          stmt.setString(paramIndex++, partsManual.getSerial_number());
	          stmt.setString(paramIndex++, partsManual.getModel());
	          stmt.setString(paramIndex++, partsManual.getManual());
	          stmt.setString(paramIndex++, partsManual.getBrand_code());
	        }
	
	        try {
	          stmt.execute();
	          stmt.close();
	          LOG.info("Successfully upserted rows: " + excelStartingRow + "-" + excelEndingRow);
	        } catch (Exception e) {
	          stmt.close();
	          var errorMessage =
	              "Failed upserting rows: " + excelStartingRow + "-" + excelEndingRow + " Exception: "
	                  + e.getMessage();
	          LOG.error(errorMessage);
	          errorList.getErrors().add(errorMessage);
	        }
	      } catch (SQLException ex) {
	        LOG.error("SQLException: " + ex.getMessage());
	      } finally {
	        try {
	          stmt.close();
	          conn.close();
	        } catch (Exception ignored) {
	        }
	      }
	      emailUtil.sendPartsManualEmail(fileName, errorList);  
      }
    } catch (IOException e) {
      e.printStackTrace();
      LOG.error("Error executeExcelFileSQLInserts. " + e.getMessage());
      String errorId = UUID.randomUUID().toString().replace("-", "");
      String errorMessage = "Excel Upload Complete for Parts Manuals file could not be processed.";
      List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
      errorCauses.add(new ErrorCauses(errorMessage));
      ErrorResponse errorResponse = new ErrorResponse("MD00005", "errorMessage", "", errorId,
          errorCauses, "Machine Data Service" + " - Parts Manual Excel Upload");
      try {
        emailUtil.sendEmail(errorResponse);
      } catch (JsonProcessingException e1) {
        e1.printStackTrace();
        LOG.error("Error sending email for executeExcelFileSQLInserts. " + e1.getMessage());
      }
    }
    watch.stop();
    LOG.info("Excel File SQL Inserts Completed. Took " + watch.getTotalTimeSeconds() + " seconds.");
    return errorList;
  }

  private List<PartsManual> parseExcelIntoList(Workbook workbook, SimpleErrorList errorList) throws IOException {
    List<PartsManual> partsManualList = new ArrayList<PartsManual>();
    Sheet sheet = workbook.getSheetAt(0);
    LOG.info("Opened workbook to sheet 0");
    /* Keep incase JM needs more SQL updates made
     * 
    String logFilePath = "c:\\logs\\sql_parts.log";
    File logFile = new File(logFilePath);
    FileOutputStream fos = new FileOutputStream(logFile, true);
    PrintStream ps = new PrintStream(fos);
    System.setOut(ps);
    */
    for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
      Row r = sheet.getRow(rowNum);
      Cell serialNumberCell = r.getCell(0, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
      Cell modelCell = r.getCell(1, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
      Cell manualCell = r.getCell(2, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
      Cell brandCell = r.getCell(3, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
      try 
      {  
    	  if (serialNumberCell == null && modelCell == null && manualCell == null) 
    	  {
    		  LOG.debug("Skipping empty row.");
    	  }
    	  else if (serialNumberCell == null) 
    	  {
    		  throw new IllegalArgumentException("Serial Number is required.");
    	  }
    	  else if (modelCell == null) 
    	  {
    		  throw new IllegalArgumentException("Model is required.");
    	  }
    	  else if (manualCell == null) 
    	  {
    		  throw new IllegalArgumentException("Manual is required.");
    	  }
    	  else if (brandCell == null) 
    	  {
    		  throw new IllegalArgumentException("Brand is required.");
    	  }
    	  else  
    	  {
    		String serialNumber = getCellValueAsString(serialNumberCell);
  	    	String model = getCellValueAsString(modelCell);
  	    	String manual = getCellValueAsString(manualCell);
  	    	String brand = getCellValueAsString(brandCell);
  	    	
  	    	if (serialNumber.length() > 20 || model.length() > 50 || manual.length() > 50 || brand.length() > 20) {
  	            throw new IllegalArgumentException("One of the values in this row exceeds maximum allowed length of characters. SerialNumber must be <= 20, model <= 50, and manual <=50. Values provided: serialNumber:" + serialNumber + " , model: "+model+" , manual: "+manual);
  	        }
  	    	
  	    	if (serialNumber.contains(";") || model.contains(";") || manual.contains(";")) {
  	            throw new IllegalArgumentException("One of the values in this row is attempting to use an invaild character. Values provided: serialNumber:" + serialNumber + " , model: "+model+" , manual: "+manual);
  	        }
  	        
  	        partsManualList.add(new PartsManual(serialNumber,model, manual, brand.toUpperCase()));  
    	  }
      } catch (Exception e) 
      {
    	  errorList.addError(String.format(PARSE_EXCEL_ERROR_MESSAGE, (rowNum+1), e.getMessage()));
    	  LOG.error(String.format(PARSE_EXCEL_ERROR_MESSAGE, (rowNum+1), e.getMessage()));
      }
    }

    LOG.info("Completed workbook");
    workbook.close();
    return partsManualList;
  }
  
  

  private String getCellValueAsString(Cell cell) {
	DataFormatter df = new DataFormatter();
	String asItLooksInExcel = df.formatCellValue(cell);
	return asItLooksInExcel;
    /*
	 switch (cell.getCellType()) {
      case STRING:
        return cell.getStringCellValue();
      case NUMERIC:
    	BigDecimal bdValue = BigDecimal.valueOf(cell.getNumericCellValue());
    	return Integer.toString(bdValue.intValue());
        //return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString(); //String.valueOf(cell.getNumericCellValue());
      default:
        return "";
    }
    */
  }
}
