package com.jlg.machine.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.inspection.defect.ProductTypes;
import com.jlg.inspection.dto.DefectTree;
import com.jlg.inspection.repository.DefectTreeRepository;
import com.jlg.machine.dto.DefectCode;
import com.jlg.machine.dto.SubmitDefect;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/amrs")
public class DefectTreeController {
	
	@Autowired DefectTreeRepository defectTreeRepository;
	/*Keep, but remove since we are not using a GUI... just nice to have incase.

	@Autowired PartsManualRepository partsManualRepository;
	
	@GetMapping("/")
    public String goToIndex(PartsManual partsManual) {
        return "index";
    }
	
	@GetMapping("/add")
    public String goToAddManualSerial(PartsManual partsManual) {
        return "add-manual-serial-number";
    }
	
	@PostMapping("/add")
    public String formPostAddManualSerial(@Valid PartsManual partsManual, BindingResult result, Model model) {
		//Pageable pageable = PageRequest.of(0, 100);
		//partsManualRepository.findFirstHundred(pageable);
		if (result.hasFieldErrors("serial_number") || result.hasFieldErrors("model") || result.hasFieldErrors("manual")) {
			model.addAttribute("message", "Failed");
        	model.addAttribute("alertClass", "alert-danger");
            return "add-manual-serial-number";
        } else {
        	partsManualRepository.save(partsManual);
        	model.addAttribute("message", "Success");
        	model.addAttribute("alertClass", "alert-success");
        	 return "add-manual-serial-number";
        }
    }
	
	@GetMapping("/search")
    public String goToSearchManualSerial(Model model) {
		//Pageable pageable = PageRequest.of(0, 50, Sort.by("serial_number").descending());
		model.addAttribute("partsManual", partsManualRepository.findSerialNumberDesc());
		model.addAttribute("searchPartsManual", new SearchPartsManual());
        return "search-manual-serial-number";
    }
	
	@PostMapping("/search")
    public String formPostSearchManualSerial(@Valid SearchPartsManual searchPartsManual, BindingResult result, Model model) {
		if (result.hasFieldErrors("serialNumber")) {			
            return "search-manual-serial-number";
        } else {
        	List<PartsManual> partsManuals = new ArrayList<PartsManual>();
        	partsManuals.add(partsManualRepository.findById(searchPartsManual.getSerialNumber()).get());
        	model.addAttribute("partsManual", partsManuals);        	
        	return "search-manual-serial-number";
        }
    }
	
	@GetMapping("/edit/{serialNumber}")
    public String showUpdateForm(@PathVariable("serialNumber") String serialNumber, Model model) {
        PartsManual partManual = partsManualRepository.findById(serialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid serial number" + serialNumber));
        model.addAttribute("partsManual", partManual);
        return "add-manual-serial-number";
    }
	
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
	
	@PostMapping("/convert")
    public String convertExcelToCsv(@RequestParam("file") MultipartFile file) throws IOException {
		// Create a ByteArrayOutputStream to hold the bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // Create an OutputStreamWriter to write characters to the ByteArrayOutputStream
        OutputStreamWriter writer = new OutputStreamWriter(baos);
        
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream());
             BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter("c:\\Temp\\output.csv"))) { // new BufferedWriter(writer) new BufferedWriter(new FileWriter("output.csv"))

            Sheet sheet = workbook.getSheetAt(0); // Get the first sheet

            for (Row row : sheet) {
                for (Cell cell : row) {
                    String cellValue = getCellValueAsString(cell);
                    bufferedWriter.write(cellValue + ",");
                }
                bufferedWriter.newLine();
            }
        }
        catch(Exception ex)
        {
        	ex.printStackTrace();
        }
        return "File converted successfully!";
    }
	
	@GetMapping("/upload") 
	public String goToUpload() {
        return "upload-manual-serial-number";
    }
	
	@PostMapping("/upload") 
	public String formPostUpload(Model model, @RequestParam("file") MultipartFile file) throws IOException {
		Workbook workbook = new XSSFWorkbook(file.getInputStream());

        // Get the first sheet
        Sheet sheet = workbook.getSheetAt(0);

        // Iterate over rows
        Iterator<Row> rowIterator = sheet.iterator();
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            // Iterate over cells
            Iterator<Cell> cellIterator = row.cellIterator();
            while (cellIterator.hasNext()) {
                Cell cell = cellIterator.next();
                
                // Get cell value based on type
                
                switch (cell.getCellType()) {
                    case STRING:
                        System.out.print(cell.getStringCellValue() + "\t");
                        break;
                    case NUMERIC:
                        System.out.print((int) cell.getNumericCellValue() + "\t"); // Cast to int to remove decimals
                        break;
                    case BOOLEAN:
                        System.out.print(cell.getBooleanCellValue() + "\t");
                        break;
                    default:
                        System.out.print("\t");
                }
                
            }
            System.out.println();
        }

        workbook.close();
        
        model.addAttribute("message", "Uploaded Excel was Successful");
    	model.addAttribute("alertClass", "alert-success");
        return "upload-manual-serial-number";
    }
	

    private String getCellValueAsString(Cell cell) {
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
*/
	
	@GetMapping("/links")
    public String index(Model model) throws IOException 
	{
		return "amrs-links";
		/*
		Optional<DefectTree> defectTreeOpt = defectTreeRepository.findById((long)19);
		String jsonDefectTree = "";
		if(defectTreeOpt.isPresent())
		{				
			jsonDefectTree = defectTreeOpt.get().getTree_json(); 
		}
		ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(jsonDefectTree);
        JsonNode productTypesNode = rootNode.path("productTypes");
        //JsonNode componentNode = rootNode.path("components");
        model.addAttribute("productTypes", jsonNodeToProductTypeList(productTypesNode));//rootNode.path("productTypes"));
        model.addAttribute("components", rootNode.path("components"));
        model.addAttribute("subcomponents", rootNode.path("subComponents"));
        model.addAttribute("defects", rootNode.path("defects"));
         return "defect-tree";
    	*/
       
    }
	
	@PostMapping("/submit")
    public String formPostDefectSubmit(@Valid SubmitDefect submitDefect, BindingResult result, Model model) throws IOException  
	{
		if (result.hasFieldErrors("productType") || result.hasFieldErrors("component") || result.hasFieldErrors("subcomponent") || result.hasFieldErrors("defect")) {			
            return "defect-tree";
        } else {
        	DefectCode defectCode = new DefectCode();
        	String baseCode = "%s-%s-%s-%s";
        	String codev1 = String.format(baseCode, submitDefect.getProductType(), submitDefect.getComponent(), submitDefect.getSubcomponent(), submitDefect.getDefect()); 
        	
        	defectCode.setDefectCodev1(codev1);        	
        	model.addAttribute("defectCode", defectCode);
        	model.addAttribute("submitDefect", submitDefect);
        	
        	Optional<DefectTree> defectTreeOpt = defectTreeRepository.findById((long)19);
    		String jsonDefectTree = "";
    		if(defectTreeOpt.isPresent())
    		{				
    			jsonDefectTree = defectTreeOpt.get().getTree_json(); 
    		}
    		          
    		ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(jsonDefectTree);
            JsonNode productTypesNode = rootNode.path("productTypes");
            //JsonNode componentNode = rootNode.path("components");
            model.addAttribute("productTypes", jsonNodeToProductTypeList(productTypesNode));//rootNode.path("productTypes"));
            model.addAttribute("components", rootNode.path("components"));
            model.addAttribute("subcomponents", rootNode.path("subComponents"));
            model.addAttribute("defects", rootNode.path("defects"));
        	return "defect-tree";
        }
    }
	
	
	private List<ProductTypes> jsonNodeToProductTypeList(JsonNode productTypesNode) {
		List<ProductTypes> productTypes = new ArrayList<>();
	    for (JsonNode node : productTypesNode) {
	    	ProductTypes productType = new ProductTypes(node.get("productType").asText(), node.get("productTypeId").asInt());
	    	productTypes.add(productType);
	    }
	    return productTypes;
	}	
}
