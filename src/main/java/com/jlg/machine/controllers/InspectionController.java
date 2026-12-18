/**
 * 
 */
package com.jlg.machine.controllers;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jlg.inspection.dto.CompleteSubmitInspectionRequest;
import com.jlg.inspection.dto.CompleteSubmitInspectionResponse;
import com.jlg.inspection.dto.CreateInspectionExistingMachine;
import com.jlg.inspection.dto.DefectTree;
import com.jlg.inspection.dto.GetInspection;
import com.jlg.inspection.dto.GetInspectionByIdResponse;
import com.jlg.inspection.dto.GetInspectionImageDTO;
import com.jlg.inspection.dto.GetInspectionPDF;
import com.jlg.inspection.dto.GetInspectionWithPagination;
import com.jlg.inspection.dto.Inspection;
import com.jlg.inspection.dto.InspectionAuditLog;
import com.jlg.inspection.dto.InspectionCustomer;
import com.jlg.inspection.dto.InspectionItem;
import com.jlg.inspection.dto.InspectionItemDetail;
import com.jlg.inspection.dto.InspectionItemDetailComment;
import com.jlg.inspection.dto.InspectionItemStatus;
import com.jlg.inspection.dto.InspectionMachine;
import com.jlg.inspection.dto.InspectionPagination;
import com.jlg.inspection.dto.InspectionPlan;
import com.jlg.inspection.dto.InspectionPlanFullResponse;
import com.jlg.inspection.dto.InspectionPlanItem;
import com.jlg.inspection.dto.InspectionPlanItemByPlanId;
import com.jlg.inspection.dto.InspectionPlanResponse;
import com.jlg.inspection.dto.InspectionStatus;
import com.jlg.inspection.dto.InspectionStatusAudit;
import com.jlg.inspection.dto.InspectionType;
import com.jlg.inspection.dto.LoadMachinesResponse;
import com.jlg.inspection.dto.Location;
import com.jlg.inspection.dto.MachineInspectionItemDetail;
import com.jlg.inspection.dto.ProductCode;
import com.jlg.inspection.dto.RejectInspectionRequest;
import com.jlg.inspection.dto.RejectInspectionResponse;
import com.jlg.inspection.dto.ReleasePIHoldResponse;
import com.jlg.inspection.dto.UpdateInspectionItemsPlanRequest;
import com.jlg.inspection.dto.UpdateMachinesXAResponse;
import com.jlg.inspection.repository.DefectProductTypeRepository;
import com.jlg.inspection.repository.DefectTreeRepository;
import com.jlg.inspection.repository.InspectionAuditLogRepository;
import com.jlg.inspection.repository.InspectionCustomerRepository;
import com.jlg.inspection.repository.InspectionItemDetailCommentRepository;
import com.jlg.inspection.repository.InspectionItemDetailRepository;
import com.jlg.inspection.repository.InspectionItemRepository;
import com.jlg.inspection.repository.InspectionItemStatusRepository;
import com.jlg.inspection.repository.InspectionMachineRepository;
import com.jlg.inspection.repository.InspectionPlanItemRepository;
import com.jlg.inspection.repository.InspectionPlanRepository;
import com.jlg.inspection.repository.InspectionRepository;
import com.jlg.inspection.repository.InspectionStatusAuditRepository;
import com.jlg.inspection.repository.InspectionStatusRepository;
import com.jlg.inspection.repository.InspectionTypeRepository;
import com.jlg.inspection.repository.LocationRepository;
import com.jlg.inspection.repository.ProductCodeRepository;
import com.jlg.machine.MachineConstants;
import com.jlg.machine.dto.ClusterGetLocalMachineRequest;
import com.jlg.machine.dto.ClusterMachine;
import com.jlg.machine.dto.GetPDIMachineResponse;
import com.jlg.machine.dto.PDIMachine;
import com.jlg.machine.exceptions.ConflictException;
import com.jlg.machine.exceptions.NotFoundException;
import com.jlg.machine.exceptions.ValidationException;
import com.jlg.machine.services.AtgService;
import com.jlg.machine.services.AzureSqlService;
import com.jlg.machine.services.AzureStorageService;
import com.jlg.machine.services.ClusterService;
import com.jlg.machine.services.InspectionAsyncService;
import com.jlg.machine.services.InspectionService;
import com.jlg.machine.util.CreateDefectTreeFullUtil;
import com.jlg.machine.util.EmailUtilCore;
import com.jlg.machine.util.PrepInspectionForSubmit;
import com.jlg.machine.validators.InspectionValidator;
import com.jlg.machine.validators.StorageManagementValidator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

/**
 * @author jhines
 *
 * Controller for getting Inspection data from Azure SQL.
 */
@RestController
@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
public class InspectionController extends BaseController{

	private static Logger LOG = LoggerFactory.getLogger(InspectionController.class);
	private static final String DEACTIVATE_MESSAGE = "The %s record was deactivated with an ID/Code of %s";
	private static final String REACTIVATE_MESSAGE = "The %s record was reactivated with an ID/Code of %s";
	private static final String CONTENT_TYPE = "Content-Type";
	private static final String CLOSED = "Closed - Complete";
	private static final String PENDING = "Pending";
	//private static final String INSPECTION_PLAN_ITEM_ADD_REMOVE = "The inspection items were successfully %s .";
	
	@Autowired LocationRepository locationRepository;
	@Autowired InspectionTypeRepository inspectionTypeRepository;
	@Autowired InspectionPlanRepository inspectionPlanRepository;
	@Autowired InspectionItemRepository inspectionItemRepository;
	@Autowired InspectionPlanItemRepository inspectionPlanItemRepository;
	@Autowired InspectionItemStatusRepository inspectionItemStatusRepository;
	@Autowired DefectProductTypeRepository defectRepository;
	@Autowired InspectionStatusRepository inspectionStatusRepository;
	@Autowired ProductCodeRepository productCodeRepository;
	@Autowired InspectionAuditLogRepository inspectionLogRepository;
	@Autowired InspectionMachineRepository inspectionMachineRepository;
	@Autowired InspectionItemDetailRepository inspectionItemDetailRepository;
	@Autowired InspectionItemDetailCommentRepository inspectionItemDetailCommentRepository;
	@Autowired DefectTreeRepository defectTreeRepository;
	@Autowired InspectionStatusAuditRepository inspectionStatusAuditRepository;
	@Autowired InspectionCustomerRepository inspectionCustomerRepository;
	@Autowired InspectionRepository inspectionRepository;
	@Autowired CreateDefectTreeFullUtil defectTreeUtil;
	@Autowired AzureSqlService sqlService;
	@Autowired AzureStorageService storageService;
	@Autowired InspectionService inspectionService;
	@Autowired PrepInspectionForSubmit inspectionComplete;
	@Autowired InspectionAsyncService inspectionAsyncService;
	@Autowired StorageManagementValidator storageValidator;
	@Autowired InspectionValidator inspectionValidator;
	@Autowired ClusterService clusterService;
	@Autowired AtgService atgService;
  @Autowired
  EmailUtilCore emailutil;
	
	//Locations----
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/location")
    public Optional<Location> getLocationById(@RequestParam String locationCode) { return locationRepository.findById(locationCode); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/locations")
    public Iterable<Location> getAllLocations() { return locationRepository.findAll(); }  // locationRepository.getActiveLocations(); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/location/create")
    public Location createLocation(@RequestBody @Valid Location location) 
	{
		Optional<Location> locationOpt = locationRepository.findById(location.getLocation_code());
		if (locationOpt.isPresent()) 
		{
			throw new ConflictException("This Location code already exist: "+location.getLocation_code());
		} else {
			 location.setActive_flag("Y");
			 return locationRepository.save(location); 
		}
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/location/update")
    public Location updateLocation(@RequestBody @Valid Location location) 
	{
		Optional<Location> locationOpt = locationRepository.findById(location.getLocation_code());
		if (locationOpt.isPresent()) {
			 Location locationDB = locationOpt.get(); 	
			 locationDB.setLocation_code(location.getLocation_code());
			 locationDB.setLocation_name(location.getLocation_name());
			 locationDB.setWarehouse_code(location.getWarehouse_code());
			 if(StringUtils.isNotBlank(location.getActive_flag()))
			 {
				 locationDB.setActive_flag(location.getActive_flag());
			 }
			 return locationRepository.save(locationDB); 
		} else {
			throw new NotFoundException("No record found for Location code: "+location.getLocation_code());
		}
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/location/deactivate")
	public ResponseEntity<?> deactivateLocationByCode(@RequestParam String locationCode) 
	{ 
		Optional<Location> locationOpt = locationRepository.findById(locationCode);
		if (locationOpt.isPresent()) {
			 Location locationDB = locationOpt.get(); 	
			 locationDB.setActive_flag("N");
			 locationRepository.save(locationDB); 
		} else {
			throw new NotFoundException("No record found for Location code: "+locationCode);
		}
		
		LOG.info(String.format(DEACTIVATE_MESSAGE, "Inspection Location", locationCode));
		return ResponseEntity.noContent().build();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/location/reactivate")
	public ResponseEntity<?> reactivateLocationByCode(@RequestParam String locationCode) 
	{ 
		Optional<Location> locationOpt = locationRepository.findById(locationCode);
		if (locationOpt.isPresent()) {
			 Location locationDB = locationOpt.get(); 	
			 locationDB.setActive_flag("Y");
			 locationRepository.save(locationDB); 
		} else {
			throw new NotFoundException("No record found for Location code: "+locationCode);
		}
		
		LOG.info(String.format(REACTIVATE_MESSAGE, "Inspection Location", locationCode));
		return ResponseEntity.noContent().build();
	}
	
	//Customer ----
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/customer")
    public Optional<InspectionCustomer> getCustomerByNumber(@RequestParam String customerNumber) { return inspectionCustomerRepository.findById(customerNumber); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/customers")
    public Iterable<InspectionCustomer> getAllCustomers() { return  inspectionCustomerRepository.findAll(); }// inspectionCustomerRepository.getActiveCustomers(); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/customer/create")
    public InspectionCustomer createCustomer(@RequestBody @Valid InspectionCustomer customer) 
	{
		Optional<InspectionCustomer> inspectionCustomerOpt = inspectionCustomerRepository.findById(customer.getCustomer_number());
		if (inspectionCustomerOpt.isPresent()) {
			throw new ConflictException("This Customer Number already exist: "+customer.getCustomer_number());
		} else {
			customer.setActive_flag("Y");
			return inspectionCustomerRepository.save(customer); 
		}
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/customer/update")
    public InspectionCustomer updateCustomer(@RequestBody @Valid InspectionCustomer customer) 
	{
		Optional<InspectionCustomer> inspectionCustomerOpt = inspectionCustomerRepository.findById(customer.getCustomer_number());
		if (inspectionCustomerOpt.isPresent()) {
			InspectionCustomer customerDB = inspectionCustomerOpt.get();
			if (StringUtils.isNotBlank(customer.getContact_email())) { customerDB.setContact_email(customer.getContact_email());}
			if (StringUtils.isNotBlank(customer.getNotification_email())) { customerDB.setNotification_email(customer.getNotification_email());}
			if (StringUtils.isNotBlank(customer.getStreet_address())) { customerDB.setStreet_address(customer.getStreet_address());}
			if (StringUtils.isNotBlank(customer.getCity())) { customerDB.setCity(customer.getCity());}
			if (StringUtils.isNotBlank(customer.getState())) { customerDB.setState(customer.getState());}
			if (StringUtils.isNotBlank(customer.getZip_code())) { customerDB.setZip_code(customer.getZip_code());}
			if (StringUtils.isNotBlank(customer.getCountry())) { customerDB.setCountry(customer.getCountry());}			
			return inspectionCustomerRepository.save(customerDB); 
		} else {
			throw new NotFoundException("No record found for Customer number: "+customer.getCustomer_number());
		}
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/customer/deactivate")
	public ResponseEntity<?> deactivateCustomerByNumber(@RequestParam String customerNumber) 
	{ 
		Optional<InspectionCustomer> customerOpt = inspectionCustomerRepository.findById(customerNumber);
		if (customerOpt.isPresent()) {
			InspectionCustomer customerDB = customerOpt.get(); 	
			customerDB.setActive_flag("N");
			inspectionCustomerRepository.save(customerDB); 
		} else {
			throw new NotFoundException("No record found for Customer number: "+customerNumber);
		}
		
		LOG.info(String.format(DEACTIVATE_MESSAGE, "Inspection Customer", customerNumber));
		return ResponseEntity.noContent().build();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/customer/reactivate")
	public ResponseEntity<?> reactivateCustomerByNumber(@RequestParam String customerNumber) 
	{ 
		Optional<InspectionCustomer> customerOpt = inspectionCustomerRepository.findById(customerNumber);
		if (customerOpt.isPresent()) {
			InspectionCustomer customerDB = customerOpt.get(); 	
			customerDB.setActive_flag("Y");
			inspectionCustomerRepository.save(customerDB); 
		} else {
			throw new NotFoundException("No record found for Customer number: "+customerNumber);
		}
		
		LOG.info(String.format(REACTIVATE_MESSAGE, "Inspection Customer", customerNumber));
		return ResponseEntity.noContent().build();
	}
	
	//Inspection Type------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/type")
    public Optional<InspectionType> getInspectionTypeById(@RequestParam Long inspectionTypeId) { return inspectionTypeRepository.findById(inspectionTypeId); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/types")
    public Iterable<InspectionType> getAllInspectionTypes() { return inspectionTypeRepository.getActiveInspectionTypes(); } //findAll(); }
	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/type")
    public InspectionType upsertInspectionType(@RequestBody @Valid InspectionType inspectionType) 
    {
		Optional<InspectionType> inspectionTypeOpt = inspectionTypeRepository.findById(inspectionType.getInspection_type_id());
		if (inspectionTypeOpt.isPresent()) {
			InspectionType inspectionTypeDB = inspectionTypeOpt.get(); 	
			inspectionTypeDB.setDescription(inspectionType.getDescription());
			inspectionTypeDB.setName(inspectionType.getName());
			return inspectionTypeRepository.save(inspectionTypeDB); 
		} else {
			inspectionType.setActive_flag("Y");
			return inspectionTypeRepository.save(inspectionType);
		}
	}

	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/type/deactivate")
	public ResponseEntity<?> deactivateInspectionTypeById(@RequestParam Long inspectionTypeId) 
	{ 
		Optional<InspectionType> inspectionTypeOpt = inspectionTypeRepository.findById(inspectionTypeId);
		if (inspectionTypeOpt.isPresent()) {
			InspectionType inspectionTypeDB = inspectionTypeOpt.get(); 	
			inspectionTypeDB.setActive_flag("N");
			inspectionTypeRepository.save(inspectionTypeDB); 
		} else {
			throw new NotFoundException("No record found for Inspection Type Id: "+inspectionTypeId);
		}
		LOG.info(String.format(DEACTIVATE_MESSAGE, "Inspection Type", inspectionTypeId));
		return ResponseEntity.noContent().build();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/type/reactivate")
	public ResponseEntity<?> reactivateInspectionTypeById(@RequestParam Long inspectionTypeId) 
	{ 
		Optional<InspectionType> inspectionTypeOpt = inspectionTypeRepository.findById(inspectionTypeId);
		if (inspectionTypeOpt.isPresent()) {
			InspectionType inspectionTypeDB = inspectionTypeOpt.get(); 	
			inspectionTypeDB.setActive_flag("Y");
			inspectionTypeRepository.save(inspectionTypeDB); 
		} else {
			throw new NotFoundException("No record found for Inspection Type Id: "+inspectionTypeId);
		}
		LOG.info(String.format(REACTIVATE_MESSAGE, "Inspection Type", inspectionTypeId));
		return ResponseEntity.noContent().build();
	}
	
	//Inspection Plan------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/plan")
    public InspectionPlanFullResponse getInspectionPlanById(@RequestParam Long inspectionPlanId) 
	{ 
		InspectionPlan inspectionPlan = inspectionPlanRepository.findById(inspectionPlanId).get();
		InspectionType inspectionType = inspectionTypeRepository.findById(inspectionPlan.getInspection_type_id()).get();
		InspectionPlanResponse inspectionPlanResponse = new InspectionPlanResponse(inspectionPlan.getInspection_plan_id(), inspectionType.getName(), inspectionPlan.getName(), inspectionPlan.getDescription_ocid(), inspectionPlan.getText_ocid(), inspectionPlan.getActive_flag(), inspectionPlan.getCreate_date(), inspectionPlan.getCreated_by());
		List<InspectionPlanItemByPlanId> inspectionPlanItems = sqlService.exec_sp_GetInspectionPlanItemsByPlanId(inspectionPlanId); //TODO - List of item for plan
		return new InspectionPlanFullResponse(inspectionPlanResponse, inspectionPlanItems);
	}	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/plans")
    public Iterable<InspectionPlan> getAllInspectionPlans() { return inspectionPlanRepository.findAll(); } //getActiveInspectionPlans(); } //
	
	//***
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/plan/create")
    public InspectionPlan createInspectionPlan(@RequestBody @Valid InspectionPlan inspectionPlan) 
	{ 
		//TODO Eventually setting this from Inspection Type Id, for now assume mPDI
		
		if(inspectionPlan.getInspection_type_id() == null) 
		{
			inspectionPlan.setInspection_type_id(Long.valueOf(1));
		}
		if(StringUtils.isBlank(inspectionPlan.getActive_flag()))
		{
			inspectionPlan.setActive_flag("Y");
		}
		if(StringUtils.isBlank(inspectionPlan.getText_ocid()))
		{
			inspectionPlan.setText_ocid("placeholder_ocid");
		}
		return inspectionPlanRepository.save(inspectionPlan); 
	}
	
	//***
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/plan/update")
    public InspectionPlan updateInspectionPlan(@RequestBody @Valid InspectionPlan inspectionPlan) 
	{
		Optional<InspectionPlan> inspectionPlanOpt = inspectionPlanRepository.findById(inspectionPlan.getInspection_plan_id());
		if (inspectionPlanOpt.isPresent()) {
			InspectionPlan inspectionPlanDB = inspectionPlanOpt.get(); 	
			inspectionPlanDB.setDescription_ocid(inspectionPlan.getDescription_ocid());
			inspectionPlanDB.setName(inspectionPlan.getName());
			if(!StringUtils.isBlank(inspectionPlan.getActive_flag()))
			{
				inspectionPlanDB.setActive_flag(inspectionPlan.getActive_flag());
			}
			
			//Eventually adding Inspection Type Id
			return inspectionPlanRepository.save(inspectionPlanDB); 
		} else {
			throw new NotFoundException("No record found for Inspection Plan Id: "+inspectionPlan.getInspection_plan_id());
		}
	}
	
	//***
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/plan/deactivate")
	public ResponseEntity<?> deactivateInspectionPlanById(@RequestParam Long inspectionPlanId) 
	{ 
		Optional<InspectionPlan> inspectionPlanOpt = inspectionPlanRepository.findById(inspectionPlanId);
		if (inspectionPlanOpt.isPresent()) {
			InspectionPlan inspectionPlanDB = inspectionPlanOpt.get(); 	
			inspectionPlanDB.setActive_flag("N");
			inspectionPlanRepository.save(inspectionPlanDB); 
		} else {
			throw new NotFoundException("No record found for Inspection Plan Id: "+inspectionPlanId);
		}
		LOG.info(String.format(DEACTIVATE_MESSAGE, "Inspection Plan", inspectionPlanId));
		return ResponseEntity.noContent().build();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/plan/reactivate")
	public ResponseEntity<?> reactivateInspectionPlanById(@RequestParam Long inspectionPlanId) 
	{ 
		Optional<InspectionPlan> inspectionPlanOpt = inspectionPlanRepository.findById(inspectionPlanId);
		if (inspectionPlanOpt.isPresent()) {
			InspectionPlan inspectionPlanDB = inspectionPlanOpt.get(); 	
			inspectionPlanDB.setActive_flag("Y");
			inspectionPlanRepository.save(inspectionPlanDB); 
		} else {
			throw new NotFoundException("No record found for Inspection Plan Id: "+inspectionPlanId);
		}
		LOG.info(String.format(REACTIVATE_MESSAGE, "Inspection Plan", inspectionPlanId));
		return ResponseEntity.noContent().build();
	}
	
	//Inspection Item------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/item")
    public Optional<InspectionItem> getInspectionItemById(@RequestParam Long inspectionItemId) { return inspectionItemRepository.findById(inspectionItemId); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/items")
    public Iterable<InspectionItem> getAllInspectionItems() { return inspectionItemRepository.findAll(); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/item")
    public InspectionItem upsertInspectionItem(@RequestBody @Valid InspectionItem inspectionItem) 
	{ 
		Optional<InspectionItem> inspectionItemOpt = inspectionItemRepository.findById(inspectionItem.getInspection_item_id());
		if (inspectionItemOpt.isPresent()) {
			InspectionItem inspectionItemDB = inspectionItemOpt.get();
			inspectionItemDB.setDescription(inspectionItem.getDescription());
			if(StringUtils.isNotBlank(inspectionItem.getActive_flag()))
			{
				inspectionItemDB.setActive_flag(inspectionItem.getActive_flag());
			}
			if(StringUtils.isNotBlank(inspectionItem.getInput_required_flag()))
			{
				inspectionItemDB.setInput_required_flag(inspectionItem.getInput_required_flag());
			}
			if(StringUtils.isNotBlank(inspectionItem.getImage_required_flag()))
			{
				inspectionItemDB.setImage_required_flag(inspectionItem.getImage_required_flag());
			}
			return inspectionItemRepository.save(inspectionItemDB);
		} else {
			if(StringUtils.isBlank(inspectionItem.getActive_flag()))
			{
				inspectionItem.setActive_flag("Y");
			}		
			return inspectionItemRepository.save(inspectionItem); 
		}
	}

	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/item/deactivate")
	public ResponseEntity<?> deactivateInspectionItemById(@RequestParam Long inspectionItemId) 
	{ 
		Optional<InspectionItem> inspectionItemOpt = inspectionItemRepository.findById(inspectionItemId);
		if (inspectionItemOpt.isPresent()) {
			InspectionItem inspectionItemDB = inspectionItemOpt.get();
			inspectionItemDB.setActive_flag("N");
			inspectionItemRepository.save(inspectionItemDB); 
		} else {
			throw new NotFoundException("No record found for Inspection Item Id: "+inspectionItemId);
		}
		
		LOG.info(String.format(DEACTIVATE_MESSAGE, "Inspection Item", inspectionItemId));
		return ResponseEntity.noContent().build();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/item/reactivate")
	public ResponseEntity<?> reactivateInspectionItemById(@RequestParam Long inspectionItemId) 
	{ 
		Optional<InspectionItem> inspectionItemOpt = inspectionItemRepository.findById(inspectionItemId);
		if (inspectionItemOpt.isPresent()) {
			InspectionItem inspectionItemDB = inspectionItemOpt.get();
			inspectionItemDB.setActive_flag("Y");
			inspectionItemRepository.save(inspectionItemDB); 
		} else {
			throw new NotFoundException("No record found for Inspection Item Id: "+inspectionItemId);
		}
		
		LOG.info(String.format(REACTIVATE_MESSAGE, "Inspection Item", inspectionItemId));
		return ResponseEntity.noContent().build();
	}
	
	//Inspection Plan Item------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/plan/item")
    public Optional<InspectionPlanItem> getInspectionPlanItemById(@RequestParam Long inspectionPlanItemId) { return inspectionPlanItemRepository.findById(inspectionPlanItemId); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/plan/items")
    public Iterable<InspectionPlanItem> getAllInspectionPlanItems() { return inspectionPlanItemRepository.findAll(); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/plan/item")
    public InspectionPlanItem upsertInspectionPlanItem(@RequestBody InspectionPlanItem inspectionPlanItem) { return inspectionPlanItemRepository.save(inspectionPlanItem); }
	
	/* Remove once mobile has cutover to use the update
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/plan/items/add")
    public AddRemoveInspectionItemsToPlanRequest addInspectionItemsToPlan(@RequestBody @Valid AddRemoveInspectionItemsToPlanRequest request) 
	{
		//Get Max sequence value
		AtomicInteger counter = new AtomicInteger(inspectionPlanItemRepository.getMaxSequenceByInspectionPlanId(request.getInspectionPlanId()));
		for (Long inspectionItemId : request.getInspectionItemIds())
		{	
			counter.incrementAndGet();
			inspectionPlanItemRepository.save(new InspectionPlanItem(request.getInspectionPlanId(), inspectionItemId, Long.valueOf(counter.longValue())));
		}
		request.setMessage(String.format(INSPECTION_PLAN_ITEM_ADD_REMOVE, "added"));
		return request; 
	}
	
	//*** 
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/plan/items/remove")
    public AddRemoveInspectionItemsToPlanRequest removeInspectionItemsFromPlan(@RequestBody @Valid AddRemoveInspectionItemsToPlanRequest request) 
	{ 
		for (Long inspectionItemId : request.getInspectionItemIds())
		{	
			InspectionPlanItem inspectionPlanItem = inspectionPlanItemRepository.getInspectionPlanItemByPlanIdAndItemId(request.getInspectionPlanId(), inspectionItemId);
			inspectionPlanItemRepository.deleteById(inspectionPlanItem.getInspection_plan_item_id());
		}
		request.setMessage(String.format(INSPECTION_PLAN_ITEM_ADD_REMOVE, "removed"));
		return request; 
	}
	*/
	
	//*** 
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/plan/items/update")
    public UpdateInspectionItemsPlanRequest updateInspectionItemsFromPlan(@RequestBody @Valid UpdateInspectionItemsPlanRequest request) 
	{ 		
		//1) GetCurrentInspectionPlanItems[] convert into a map to easily removed and what is left need removed from plan
		List<InspectionPlanItemByPlanId> currentInspectionPlanItems = sqlService.exec_sp_GetInspectionPlanItemsByPlanId(request.getInspectionPlanId());		
		Map<Long, InspectionPlanItemByPlanId> currentInspectionPlanItemsMap = currentInspectionPlanItems.stream().collect(Collectors.toMap(InspectionPlanItemByPlanId::getInspectionPlanItemId, Function.identity()));

		for (InspectionPlanItemByPlanId updatedInspectionPlanItemByPlanId : request.getInspectionPlanItems())
		{	
			//2) If no InspectionPlanItemId exist, need to add new inspection item to plan.
			if(updatedInspectionPlanItemByPlanId.getInspectionPlanItemId() == null || updatedInspectionPlanItemByPlanId.getInspectionPlanItemId() == 0)
			{
				// New Inspection Plan Item adding to this Plan
				InspectionPlanItem addedInspectionPlanItem = inspectionPlanItemRepository.save(new InspectionPlanItem(request.getInspectionPlanId(), updatedInspectionPlanItemByPlanId.getInspectionItemId(), Long.valueOf(updatedInspectionPlanItemByPlanId.getSequence())));
				updatedInspectionPlanItemByPlanId.setInspectionPlanItemId(addedInspectionPlanItem.getInspection_plan_item_id());
			}else {
				// Already exists
				InspectionPlanItem currentInspectionPlanItem = inspectionPlanItemRepository.findById(updatedInspectionPlanItemByPlanId.getInspectionPlanItemId()).get();
				// Update Sequence
				currentInspectionPlanItem.setSequence(Long.valueOf(updatedInspectionPlanItemByPlanId.getSequence()));
				inspectionPlanItemRepository.save(currentInspectionPlanItem);
			}
			//3) Update Sequence for all by inspectionPlanItemId when doing the save()
			
			//4) Remove from current inspection items and anything remaining needs removed.
			currentInspectionPlanItemsMap.remove(updatedInspectionPlanItemByPlanId.getInspectionPlanItemId());
		}
		
		for (Map.Entry<Long, InspectionPlanItemByPlanId> entry : currentInspectionPlanItemsMap.entrySet()) 
		{
			Long inspectionPlanItemId = entry.getKey();
			inspectionPlanItemRepository.deleteById(inspectionPlanItemId);
		}
		
		return request;
	}
	
	
	/* Hold on delete
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@DeleteMapping(API_VERSION_1+"/inspection/plan/item")
	public ResponseEntity<?> deleteInspectionPlanItemById(@RequestParam Long inspectionPlanItemId) { 
		inspectionPlanItemRepository.deleteById(inspectionPlanItemId);
		LOG.info(String.format(DELETE_MESSAGE, "Inspection Plan Item", inspectionPlanItemId));
		return ResponseEntity.noContent().build();
	}
	*/
	
	//Inspection Item Status------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/item/status")
    public Optional<InspectionItemStatus> getInspectionMachineItemStatusById(@RequestParam Long inspectionItemStatusId) { return inspectionItemStatusRepository.findById(inspectionItemStatusId); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/item/statuses")
    public Iterable<InspectionItemStatus> getAllInspectionMachineItemStatuses() { return inspectionItemStatusRepository.findAll(); }
	
	/* Keep, but don't expose until Admin
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/item/status")
    public InspectionItemStatus upsertInspectionMachineItemStatus(@RequestBody InspectionItemStatus inspectionMachineItemStatus) { return inspectionItemStatusRepository.save(inspectionMachineItemStatus); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@DeleteMapping(API_VERSION_1+"/inspection/item/status")
	public ResponseEntity<?> deleteInspectionMachineItemStatusById(@RequestParam Long inspectionItemStatusId) { 
		inspectionItemStatusRepository.deleteById(inspectionItemStatusId);
		LOG.info(String.format(DELETE_MESSAGE, "Inspection Machine Item Status", inspectionItemStatusId));
		return ResponseEntity.noContent().build();
	}
	*/
	
	//Defect------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(value = API_VERSION_1+"/inspection/defect/tree/create", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> insertNewDefectTreeVersion(@RequestParam int version) 
	{		
		try {
			String fullJson = defectTreeUtil.createFullDefectTreeJSON();
			DefectTree defectTree = sqlService.exec_sp_InsertDefectTree(version, fullJson);
			LOG.info("New Defect Tree Id is: "+defectTree.getTree_id());
			return new ResponseEntity<>(fullJson, HttpStatus.OK); 
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity<>("{\"message\": \"Error when creating Full Defect Tree\"}", HttpStatus.BAD_REQUEST); 
		}		
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(value = API_VERSION_1+"/inspection/defect/details", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getDefectTreeTextByCompositeIds(@RequestParam Long treeVersion, @RequestParam Integer productTypeId, @RequestParam Integer componentId, @RequestParam Integer subComponentId, @RequestParam Integer defectId) 
	{
		
		// Validation on each parameter
		if (defectId != null && defectId != 0 && subComponentId != null && subComponentId != 0 && componentId != null && componentId != 0 && productTypeId != null && productTypeId != 0) 
		{
			try {
				if (treeVersion == null || treeVersion == 0)
				{
					treeVersion = defectTreeRepository.getLatestDefectVersionNumber();
				}
				
				Optional<DefectTree> defectTreeOpt = defectTreeRepository.findById(treeVersion);
				if(defectTreeOpt.isPresent())
				{
					String defectCompositeCode = treeVersion +"-" +productTypeId + "-"+componentId+"-"+subComponentId+"-"+defectId;
					return new ResponseEntity<>(inspectionService.getDefectDetailsByCompositeCode(defectCompositeCode, defectTreeOpt.get()), HttpStatus.OK);
				}else {
					return new ResponseEntity<>("{\"message\": \"The Tree Version is not valid.\"}", HttpStatus.BAD_REQUEST);
				}
			} catch (Exception e) {
				e.printStackTrace();
				return new ResponseEntity<>("{\"message\": \"Error when creating Full Defect Tree\"}", HttpStatus.BAD_REQUEST); 
			}	
		}
		else 
		{
			return new ResponseEntity<>("{\"message\": \"Missing parameters in request. All parameters are required to get a full defect tree entry.\"}", HttpStatus.BAD_REQUEST);
		}		
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/defect/trees")
    public Iterable<DefectTree> getAllDefectTrees() { return defectTreeRepository.findAll(); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(value = API_VERSION_1+"/inspection/defect/tree", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getFullDefectTree(@RequestParam Long version) 
	{		
		try {			
			//Optional<DefectTree> defectTreeOpt = defectTreeRepository.findById(version);
			DefectTree defectTree = defectTreeRepository.getDefectTreeByVersion(version.intValue());
			if(defectTree != null)
			{				
				return new ResponseEntity<>(defectTree.getTree_json(), HttpStatus.OK); 
			}else {
				return new ResponseEntity<>("{\"message\": \"The Tree Version is not valid.\"}", HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity<>("{\"message\": \"Error when creating Full Defect Tree\"}", HttpStatus.BAD_REQUEST); 
		}		
	}
	
	
	//Inspection Status------	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/status")
    public Optional<InspectionStatus> getInspectionStatusById(@RequestParam Long inspectionStatusId) { return inspectionStatusRepository.findById(inspectionStatusId); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/statuses")
    public Iterable<InspectionStatus> getAllInspectionStatuses() { return inspectionStatusRepository.findAll(); }

	
	/* Keep, but don't expose.
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/admin/status")
    public InspectionStatus upsertInspectionStatus(@RequestBody InspectionStatus inspectionStatus) { return inspectionStatusRepository.save(inspectionStatus); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@DeleteMapping(API_VERSION_1+"/inspection/admin/status")
	public ResponseEntity<?> deleteInspectionStatusById(@RequestParam Long inspectionStatusId) { 
		inspectionStatusRepository.deleteById(inspectionStatusId);
		LOG.info(String.format(DELETE_MESSAGE, "Inspection Status", inspectionStatusId));
		return ResponseEntity.noContent().build();
	}
	*/
	
	//Product Code Lookup------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/product/code")
    public Optional<ProductCode> getProductCodeById(@RequestParam String productCode) { return productCodeRepository.findById(productCode); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/product/codes")
    public Iterable<ProductCode> getAllProductCodes() { return productCodeRepository.findAll(); } //.getActiveProductCodes(); } //findAll(); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/product/code/create")
    public ProductCode createProductCode(@RequestBody @Valid ProductCode productCode) 
	{ 
		Optional<ProductCode> productCodeOpt = productCodeRepository.findById(productCode.getProduct_code());
		if (productCodeOpt.isPresent()) 
		{
			throw new ConflictException("This Product code already exist: "+productCode.getProduct_code());
		} 
		else 
		{
			if(StringUtils.isBlank(productCode.getActive_flag()))
			{
				productCode.setActive_flag("Y");
			}	
			return productCodeRepository.save(productCode);
		}		 
	}
	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/product/code/update")
    public ProductCode updateProductCode(@RequestBody @Valid ProductCode productCode) 
	{ 
		Optional<ProductCode> productCodeOpt = productCodeRepository.findById(productCode.getProduct_code());
		if (productCodeOpt.isPresent()) {
			ProductCode productCodeDB = productCodeOpt.get(); 	
			productCodeDB.setProduct_code_description(productCode.getProduct_code_description());
			productCodeDB.setInspection_plan_id(productCode.getInspection_plan_id());
			if(StringUtils.isNotBlank(productCode.getActive_flag()))
			{
				productCodeDB.setActive_flag(productCode.getActive_flag());
			}
			return productCodeRepository.save(productCodeDB); 
		} else {
			throw new NotFoundException("No record found for Product code: "+productCode);
		}
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/product/code/deactivate")
	public ResponseEntity<?> deactivateProductCodeById(@RequestParam String productCode) 
	{ 
		Optional<ProductCode> productCodeOpt = productCodeRepository.findById(productCode);
		if (productCodeOpt.isPresent()) {
			ProductCode productCodeDB = productCodeOpt.get(); 	
			productCodeDB.setActive_flag("N");
			productCodeRepository.save(productCodeDB); 
		} else {
			throw new NotFoundException("No record found for Product code: "+productCode);
		}
		LOG.info(String.format(DEACTIVATE_MESSAGE, "Product Code", productCode));
		return ResponseEntity.noContent().build();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PutMapping(API_VERSION_1+"/inspection/product/code/reactivate")
	public ResponseEntity<?> reactivateProductCodeById(@RequestParam String productCode) 
	{ 
		Optional<ProductCode> productCodeOpt = productCodeRepository.findById(productCode);
		if (productCodeOpt.isPresent()) {
			ProductCode productCodeDB = productCodeOpt.get(); 	
			productCodeDB.setActive_flag("Y");
			productCodeRepository.save(productCodeDB); 
		} else {
			throw new NotFoundException("No record found for Product code: "+productCode);
		}
		LOG.info(String.format(REACTIVATE_MESSAGE, "Product Code", productCode));
		return ResponseEntity.noContent().build();
	}
	
	//Inspection Audit Logs------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/log")
    public List<InspectionAuditLog> getMachineLogBySerialNumber(@RequestParam String serialNumber) { return inspectionLogRepository.findLogsBySerialNumberDesc(serialNumber); }	
	
	/* Keep, don't expose
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/log")
    public InspectionAuditLog upsertMachineInterface(@RequestBody InspectionAuditLog inspectionAuditLog) { return inspectionLogRepository.save(inspectionAuditLog); }
    */
	
	//Machine------
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/machine")
    public Optional<InspectionMachine> getInspectionMachineBySerialNumber(@RequestParam String serialNumber) { return inspectionMachineRepository.findById(serialNumber); }	
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/machine/create")
    public CreateInspectionExistingMachine createNewInspectionExistingMachine(@RequestBody @Valid CreateInspectionExistingMachine request) 
	{ 
		Long newInspectionId = inspectionService.createNewInspectionForExistingMachine(request.getSerialNumber());		
		if(newInspectionId == null) 
		{ 
			throw new NotFoundException("No record found for Serial Number when trying to recreate new inspection: "+request.getSerialNumber());
		}
		else 
		{ 
			request.setNewInspectionId(newInspectionId);
			return request;	
		}					
	}
	
	/*Keep, don't expose
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/machines")
    public Iterable<InspectionMachine> getAllInspectionMachines() { return inspectionMachineRepository.findAll(); }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/machine")
    public InspectionMachine upsertInspectionMachine(@RequestBody InspectionMachine inspectionMachine) 
	{ 
		try
		{
			InspectionMachine machine =  inspectionMachineRepository.save(inspectionMachine); 
			inspectionLogRepository.save(new InspectionAuditLog(inspectionMachine.getSerial_number(), String.format(UPSERT_MESSAGE, "successful") , "INSP001"));
			LOG.info(String.format(UPSERT_LOGGER_MESSAGE, "succeeded", inspectionMachine.getSerial_number()));
			return machine;
		} 
		catch (Exception ex)
		{
			inspectionLogRepository.save(new InspectionAuditLog(inspectionMachine.getSerial_number(), String.format(UPSERT_MESSAGE, "failed. "+ex.getMessage()) , "INSP002") );
			LOG.info(String.format(UPSERT_LOGGER_MESSAGE, "failed", inspectionMachine.getSerial_number()));
			return inspectionMachine;
		}
	}
	*/
	
	//InspectionItemDetail----	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/inspections/item")
    public MachineInspectionItemDetail getInspectionItemDetailById(@RequestParam Long inspectionItemDetailId) {
		LOG.info("Calling getInspectionItemDetailById for inspectionItemDetailId: "+ inspectionItemDetailId);
		Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(inspectionItemDetailId);
		if (itemDetailOptional.isPresent()) {			
			 return inspectionService.buildItemDetail(itemDetailOptional.get()); 	
		} else {
		      throw new NotFoundException("No record found for Inspection Item Detail Id: "+inspectionItemDetailId);
		}	
	}
	
	@Transactional
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/inspections/item")
    public MachineInspectionItemDetail updateInspectionItemDetail(@Valid @RequestBody MachineInspectionItemDetail inspectionItemDetailRequest) 
	{   
		LOG.info("Calling updateInspectionItemDetail");
		inspectionValidator.validate(inspectionItemDetailRequest);
		return inspectionService.updateInspectionItemDetail(inspectionItemDetailRequest);
	}
	
	
	@Transactional
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@PostMapping(path = API_VERSION_1+"/inspection/inspections/item/image", produces = MediaType.APPLICATION_JSON_VALUE)
	public MachineInspectionItemDetail upsertInspectionItemDetailWithImage(@RequestPart("file") MultipartFile file, @RequestPart("data") MachineInspectionItemDetail data) 
	{
        LOG.info("Update Inspection Item Detail with Image, for inspectionItemDetailId: "+ data.getInspectionItemDetailId());  	        
        inspectionValidator.validate(data);
        storageValidator.validate(file);
        return inspectionService.upsertInspectionItemDetailWithImage(file, data);               
    }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/inspections/item/image")
	public @ResponseBody ResponseEntity<byte[]> getItemDetailImageFromAZStorage(HttpServletRequest request, @RequestParam("imageName") String imageName, @RequestParam("inspectionId") String inspectionId, @RequestParam("inspectionItemDetailId") String inspectionItemDetailId) {
	    LOG.info("Start downloadFileFromAzureStorage");
	    storageValidator.validateGet(imageName);
	    GetInspectionImageDTO imageDTO = storageService.getInspectionFileFromAZStorage(imageName, inspectionId, inspectionItemDetailId);
	    return ResponseEntity
	    		.ok()
	    		.header(CONTENT_TYPE, imageDTO.getContentType())
		        .body(imageDTO.getImageBA());
	 }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@DeleteMapping(API_VERSION_1+"/inspection/inspections/item/image")
	public @ResponseBody ResponseEntity<?> deleteItemDetailImageFromDatabase(@RequestParam("inspectionItemDetailId") Long inspectionItemDetailId) {
	    LOG.info("Start deleteItemDetailImageFromDatabase");
	    inspectionService.deleteInspectionItemDetailImageFromDB(inspectionItemDetailId);
	    return ResponseEntity.noContent().build();
	}
	
	//InspectionItemDetailComments----
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/inspections/item/comment")
    public List<InspectionItemDetailComment> getItemDetailCommentByItemDetailId(@RequestParam Long inspectionItemDetailId) 
	{
		LOG.info("getItemDetailCommentByItemDetailId");
		return inspectionService.getItemDetailCommentsByItemDetailId(inspectionItemDetailId);
	}
		
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/inspections/item/comment")
    public InspectionItemDetailComment insertInspectionItemDetailComment(@RequestBody InspectionItemDetailComment inspectionItemDetailComment) { 
		inspectionItemDetailComment.setInspection_item_detail_comment_id(null); //Ensure this is only for Insert, no updates.
		inspectionValidator.validateInspectionItemDetailCommentRequest(inspectionItemDetailComment.getInspection_item_detail_id(), inspectionItemDetailComment.getUsername(), inspectionItemDetailComment.getComment());
		return inspectionItemDetailCommentRepository.save(inspectionItemDetailComment); 
	}

	//InspectionStatusAudit----	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/status/audit")
    public List<InspectionStatusAudit> getInspectionStatusAuditById(@RequestParam Long inspectionStatusAuditId, @RequestParam Long inspectionId) 
	{ 
		if (inspectionStatusAuditId != null && inspectionId != null)
		{
			return inspectionService.getInspectionStatusAuditById(inspectionStatusAuditId, inspectionId); 
		}else {
			throw new ValidationException(MachineConstants.VALIDATION_MESSAGES.get(17), MachineConstants.INSPECTION_SERVICE);
		}
	}	
	
	/* Keep, but not needed.
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@PostMapping(API_VERSION_1+"/inspection/status/audit")
    public InspectionStatusAudit insertInspectionStatusAudit(@RequestBody InspectionStatusAudit inspectionStatusAudit) {
		inspectionStatusAudit.setInspection_status_audit_id(null); //Ensure this is only for Insert, no updates.		
		return inspectionStatusAuditRepository.save(inspectionStatusAudit); 
	}
	*/
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@GetMapping(value = API_VERSION_1+"/inspection/machine/load/single", produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> loadSinglePDIMachine(@RequestParam String serialNumber) 
	{ 
		LOG.info("loadSinglePDIMachine from Boomi - serialNumber: "+ serialNumber);
		boolean loadedSingleMachine = inspectionService.loadSinglePDIMachine(serialNumber);
		return new ResponseEntity<String>("{\"loadedSingleMachine\": "+loadedSingleMachine+", \"message\": \"Load Single Machine ran.\" }", HttpStatus.OK);
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(value = API_VERSION_1+"/inspection/machine/load/single/json", produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> loadSinglePDIMachineFromJSON(@RequestBody PDIMachine pdiMachineWConfig) 
	{ 
		boolean loadedSingleMachine = inspectionService.loadSinglePDIMachineJSON(pdiMachineWConfig);
		return new ResponseEntity<String>("{\"loadedSingleMachine\": "+loadedSingleMachine+", \"message\": \"Load Single Machine ran.\" }", HttpStatus.OK);
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@GetMapping(value = API_VERSION_1+"/inspection/machine/recreate", produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> recreateInspectionSingleMachine(@RequestParam String serialNumber) 
	{ 
		LOG.info("recreateInspectionSingleMachine - serialNumber: "+ serialNumber);
		Long newInspectionId = inspectionService.createNewInspectionForExistingMachine(serialNumber);
		return new ResponseEntity<String>("{\"serialNumber\": "+serialNumber+", \"message\": \"Created new inspection. inspectionId is "+newInspectionId+" \" }", HttpStatus.OK);
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@GetMapping(API_VERSION_1+"/inspection/machines/load")
    public LoadMachinesResponse loadPDIMachines() 
	{ 
		LOG.info("Calling loadPDIMachines - SECURED");
		inspectionAsyncService.executeLoadMachinesExecutor();
		return new LoadMachinesResponse();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@GetMapping(API_VERSION_1+"/inspection/cleanup")
    public @ResponseBody ResponseEntity<String> cleanUpOlderInspections() 
	{
		inspectionAsyncService.cleanUpOlderInspections();
		return new ResponseEntity<String>("{\"message\": \"Clean Up Job has started.\" }", HttpStatus.OK);
	}
	
	/*
	 * Removed because new steps are to run Prep-Submit, Submit Inspection, Complete Inspection 
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/prep-complete")
    public LoadMachinesResponse prepInspectionComplete(@RequestParam Long inspectionId) 
	{ 
		inspectionComplete.prepInspectionForSubmit(inspectionId);
		return new LoadMachinesResponse("Finished", "The inspection has been prepped for submitting for inspectionId: "+inspectionId);
	}
	*/
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/prep-submit")
    public LoadMachinesResponse prepInspectionSubmit(@RequestParam Long inspectionId) 
	{ 
		inspectionComplete.prepInspectionForSubmit(inspectionId);
		return new LoadMachinesResponse("Finished", "The inspection has been prepped for submitting for inspectionId: "+inspectionId);
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/prep-reject")
    public RejectInspectionResponse prepInspectionRejection(@RequestParam Long inspectionId) 
	{ 
		inspectionService.rejectInspectionItemDetail(inspectionId);
		return new RejectInspectionResponse(inspectionId, "Rejected");
	}
	
	
	/*
	 * Direct Call to Get PDI Machine details from Boomi 
	 */
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/machine/pdi")
    public ResponseEntity<GetPDIMachineResponse> getPDIMachines(@RequestParam(name = "serialNumber", required = false) String serialNumber, @RequestParam(name = "location", required = false) String location) 
	{ 
		if (StringUtils.isBlank(serialNumber) && StringUtils.isBlank(location))
		{
			HttpHeaders headers = new HttpHeaders();
		    headers.setContentType(MediaType.APPLICATION_JSON);
			return new ResponseEntity<>(new GetPDIMachineResponse() , headers, HttpStatusCode.valueOf(400));
		}
		else
		{
			return new ResponseEntity<GetPDIMachineResponse>(inspectionService.getPDIMachines(serialNumber, location), HttpStatusCode.valueOf(200));
		}		
	}
	
	//Inspections
	/*
	 * This method is for OLE Inspection Home to get a list of inspections by filters
	 */
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/inspections/filters")
    public GetInspectionWithPagination getInspectionsByFilters(@RequestParam(required = false) String locationCodes, 
    												   @RequestParam(required = false) String inspectionStatusIds, 
    												   @RequestParam(required = false) String serialNumber, 
    												   @RequestParam(required = false, defaultValue = "1") String pageNumber, 
    												   @RequestParam(required = false, defaultValue = "24") String pageSize, 
    												   @RequestParam(required = false, defaultValue = "inspectionStatusName") String sortByField, 
    												   @RequestParam(required = false, defaultValue = "asc") String sortDirection,    												  
    												   HttpServletRequest request) 
	{
		LOG.info("getInspectionsByFilters with the following params locationCodes: "+locationCodes+", inspectionStatusIds: "+inspectionStatusIds+", serialNumber: "+serialNumber+", pageNumber: "+pageNumber+", pageSize: "+pageSize+", sortByField: "+sortByField+", sortDirection: "+sortDirection);
		List<GetInspection> inspections = sqlService.getInspectionsByFiltersWithPagination(locationCodes, inspectionStatusIds, serialNumber, pageNumber, pageSize, sortByField, sortDirection);
		int totalRecords = sqlService.getInspectionsByFiltersWithPaginationTotalRecords(locationCodes, inspectionStatusIds, serialNumber);
	    int totalPages = (int) Math.ceil((double) totalRecords / Integer.parseInt(pageSize)); 	    
	   
	   // Removing nextUrl for now, since the FrontEnd calls ATG not this endpoint directly. 
	   /*
	     * 
	    StringBuffer requestURL = request.getRequestURL();
	    String queryString = request.getQueryString();
	    requestURL.append("?").append(queryString);
	    int nextPageNumber = Integer.parseInt(pageNumber) + 1;
	    
	    String nextUrl = "";
	    if (nextPageNumber <= totalPages)
	    {
	    	nextUrl = requestURL.toString().replace("pageNumber="+pageNumber, "pageNumber="+nextPageNumber);
	    }
	    */
		InspectionPagination pagination = new InspectionPagination(Integer.parseInt(pageSize), Integer.parseInt(pageNumber), totalPages, sortByField, sortDirection, null);
		return new GetInspectionWithPagination(inspections, pagination);
	}

	/*
	 * V2 method for OLE Inspection Home to get a list of inspections by filters including inspectionTypeIds
	 */
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_2+"/inspection/inspections/filters")
    public GetInspectionWithPagination getInspectionsByFiltersV2(@RequestParam(required = false) String locationCodes, 
    												   @RequestParam(required = false) String inspectionStatusIds, 
    												   @RequestParam(required = false) String serialNumber, 
    												   @RequestParam(required = false) String inspectionTypeIds,
    												   @RequestParam(required = false, defaultValue = "1") String pageNumber, 
    												   @RequestParam(required = false, defaultValue = "24") String pageSize, 
    												   @RequestParam(required = false, defaultValue = "inspectionStatusName") String sortByField, 
    												   @RequestParam(required = false, defaultValue = "asc") String sortDirection,    												  
    												   HttpServletRequest request) 
	{
		LOG.info("getInspectionsByFiltersV2 with the following params locationCodes: "+locationCodes+", inspectionStatusIds: "+inspectionStatusIds+", serialNumber: "+serialNumber+", inspectionTypeIds: "+inspectionTypeIds+", pageNumber: "+pageNumber+", pageSize: "+pageSize+", sortByField: "+sortByField+", sortDirection: "+sortDirection);
		List<GetInspection> inspections = sqlService.getInspectionsByFiltersWithPaginationV2(locationCodes, inspectionStatusIds, serialNumber, inspectionTypeIds, pageNumber, pageSize, sortByField, sortDirection);
		int totalRecords = sqlService.getInspectionsByFiltersWithPaginationTotalRecordsV2(locationCodes, inspectionStatusIds, serialNumber, inspectionTypeIds);
	    int totalPages = (int) Math.ceil((double) totalRecords / Integer.parseInt(pageSize)); 	    
		InspectionPagination pagination = new InspectionPagination(Integer.parseInt(pageSize), Integer.parseInt(pageNumber), totalPages, sortByField, sortDirection, null);
		return new GetInspectionWithPagination(inspections, pagination);
	}

	/*
	 * This method is for OLE to Get a single inspection with configuration
	 */
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@Transactional
	@GetMapping(API_VERSION_1+"/inspection")
    public GetInspectionByIdResponse getInspectionById(@RequestParam Long inspectionId,  @RequestParam(required = false, defaultValue = "0") int forMobile) 
	{ 
		LOG.info("forMobile = "+ forMobile);
		return inspectionService.getInspectionById(inspectionId, forMobile);
	}
	
	/*
	 * Direct Call to Get Cluster API
	 */
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/machine/cluster")
    public ResponseEntity<ClusterMachine> getClusterLocalMachine(@RequestParam(name = "serialNumber", required = false) String serialNumber, @RequestParam(name = "customerNumber", required = false) String customerNumber, @RequestParam(name = "requestType", required = false) String requestType) 
	{ 
		if (StringUtils.isBlank(serialNumber) && StringUtils.isBlank(customerNumber))
		{
			HttpHeaders headers = new HttpHeaders();
		    headers.setContentType(MediaType.APPLICATION_JSON);		    
			return new ResponseEntity<>(new ClusterMachine(), headers, HttpStatusCode.valueOf(400));
		}
		else
		{
			return new ResponseEntity<ClusterMachine>(clusterService.getSingleLocalMachineFromCluster(new ClusterGetLocalMachineRequest(serialNumber, requestType)), HttpStatusCode.valueOf(200));
		}		
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/complete")
    public CompleteSubmitInspectionResponse completeInspectionById(@RequestBody CompleteSubmitInspectionRequest completeInspectionRequest) 
	{ 
		LOG.info("Calling completeInspectionById for inspectionId: "+ completeInspectionRequest.getInspectionId());
		inspectionValidator.validateUpdateInspectionStatus(completeInspectionRequest.getInspectionId(), (long) 3, completeInspectionRequest.getUsername(), "Completing the inspection.");
		inspectionAsyncService.executeCompleteInspectionExecutor(completeInspectionRequest.getInspectionId(), completeInspectionRequest.getUsername());
		return new CompleteSubmitInspectionResponse(completeInspectionRequest.getInspectionId(), CLOSED);
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(value = API_VERSION_1+"/inspection/complete/stream", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<InspectionAsyncService.StepUpdate>> completeStreamInspectionById(@RequestBody CompleteSubmitInspectionRequest completeInspectionRequest) 
	{ 
		LOG.info("Calling completeInspectionById for inspectionId: "+ completeInspectionRequest.getInspectionId());
		inspectionValidator.validateUpdateInspectionStatus(completeInspectionRequest.getInspectionId(), (long) 3, completeInspectionRequest.getUsername(), "Completing the inspection.");
		
		 return Flux.<ServerSentEvent<InspectionAsyncService.StepUpdate>>create(
		   (FluxSink<ServerSentEvent<InspectionAsyncService.StepUpdate>> sink) -> {

		     // Give the lambda an explicit target type
		     Consumer<InspectionAsyncService.StepUpdate> push = upd -> {
		       String evt;
		       switch (upd.type()) {
		         case "START":
		         case "STEP":  evt = "update";   break;
		         case "DONE":  evt = "complete"; break;
		         case "ERROR": evt = "error";    break;
		         default:      evt = "update";
		       }

		       sink.next(ServerSentEvent.<InspectionAsyncService.StepUpdate>builder()
		           .event(evt)
		           .data(upd)
		           .build());
		     };

		     CompletableFuture<Void> cf = inspectionAsyncService.executeCompleteStreamInspectionExecutor(push, completeInspectionRequest.getInspectionId(), completeInspectionRequest.getUsername());

		     cf.whenComplete((ok, ex) -> {
		       if (ex != null) {
		         sink.next(ServerSentEvent.<InspectionAsyncService.StepUpdate>builder()
		             .event("error")
		             .data(InspectionAsyncService.StepUpdate.of("ERROR", ex.getMessage(), -1))
		             .build());
		       }
		       sink.next(ServerSentEvent.<InspectionAsyncService.StepUpdate>builder()
		           .event("complete")
		           .data(InspectionAsyncService.StepUpdate.of("DONE", "Stream closing", 100))
		           .build());
		       sink.complete(); // closes normally with HTTP 200 OK
		     });

		     sink.onCancel(() -> cf.cancel(true));
		     sink.onDispose(() -> { if (!cf.isDone()) cf.cancel(true); });
		   }
		 );
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/reject")
    public RejectInspectionResponse rejectInspectionById(@RequestBody RejectInspectionRequest rejectInspectionRequest) 
	{ 		
		inspectionValidator.validateRejectInspectionStatus(rejectInspectionRequest, (long) 4, "Rejecting the inspection.");
		return inspectionService.rejectInspectionById(rejectInspectionRequest);
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/submit")
    public CompleteSubmitInspectionResponse submitInspectionById(@RequestBody CompleteSubmitInspectionRequest submitInspectionRequest) 
	{ 
		LOG.info("Calling submitInspectionById for inspectionId: "+ submitInspectionRequest.getInspectionId() + " inspectorUsername: "+ submitInspectionRequest.getUsername());
		inspectionValidator.validateUpdateInspectionStatus(submitInspectionRequest.getInspectionId(), (long) 2, submitInspectionRequest.getUsername(), "Submitting the inspection.");
		inspectionAsyncService.executeSubmitInspectionExecutorExecutor(submitInspectionRequest);
		return new CompleteSubmitInspectionResponse(submitInspectionRequest.getInspectionId(), PENDING);
	}
	
	
	/*
	 * Generic update an inspection status. E.g. From Open to Review
	 */
	/*
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/status")
    public InspectionStatusAudit updateInspectionStatusByInspectionId(@RequestBody InspectionStatusAudit inspectionStatusAudit) 
	{
		inspectionValidator.validateUpdateInspectionStatus(inspectionStatusAudit);		
		return inspectionService.updateInspectionStatusByInspectionId(inspectionStatusAudit);		
	}
	*/
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/download/pdf")
	public @ResponseBody ResponseEntity<byte[]> getPDFFromAZStorage(HttpServletRequest request, @RequestParam("inspectionId") String inspectionId) {
	    LOG.info("Start getPDFFromAZStorage");
	    storageValidator.validateGetPDF(inspectionId);
	    LOG.info("Calling Inspection Repo to get pdfFileName"); 
	    Optional<Inspection> inspectionOpt = inspectionRepository.findById(Long.parseLong(inspectionId));
	    if(inspectionOpt.isPresent())
		{
	    	Inspection inspection = inspectionOpt.get();
	    	GetInspectionPDF inspectionPDF = storageService.getInspectionPDFFromAZStorage(inspection.getInspection_pdf_name(), inspectionId);
		    return ResponseEntity
		    		.ok()
		    		.header(CONTENT_TYPE, inspectionPDF.getContentType())
			        .body(inspectionPDF.getPdfBA());
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
		}
	  }
	
	/*
	 * No longer generated on Complete, now its on Submit for Review
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/generate/pdf")
	public @ResponseBody ResponseEntity<byte[]> generatePDFFromAZStorage(HttpServletRequest request, @RequestParam("inspectionId") String inspectionId) {
	    LOG.info("Start getPDFFromAZStorage");
	    storageValidator.validateGetPDF(inspectionId);
	    LOG.info("Calling Inspection Repo to get pdfFileName"); 
	    Optional<Inspection> inspectionOpt = inspectionRepository.findById(Long.parseLong(inspectionId));
	    if(inspectionOpt.isPresent())
		{
	    	try
	    	{
	    	Inspection inspection = inspectionOpt.get();
	    	byte[] pdfByteArray = inspectionService.generatePDFAndStore(inspection.getInspection_id());
		    return ResponseEntity
		    		.ok()
		    		.header(CONTENT_TYPE, "application/pdf")
			        .body(pdfByteArray);
	    	}catch (IOException | SAXException | TransformerException e) {				
				e.printStackTrace();
				LOG.error("Error generating PDF and storing it to storage account. Error: "+ e.getMessage());
				throw new NotFoundException("Error generating PDF for Inspection Id: "+inspectionId);
			}
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
		}
	  }
	*/
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@GetMapping(API_VERSION_1+"/inspection/machines/update")
    public UpdateMachinesXAResponse updateAllMachinesFromXA() 
	{ 
		inspectionAsyncService.executeSyncMachineDetailsWithXAExecutor();
		return new UpdateMachinesXAResponse();
	}
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE})
	@Transactional
	@GetMapping(API_VERSION_1+"/inspection/machine/release-hold")
    public ReleasePIHoldResponse releasePIHold(@RequestParam("serialNumber") String serialNumber) 
	{ 
		ReleasePIHoldResponse holdResponse = inspectionService.releasePIHold(serialNumber);
		return holdResponse;
	}
	
	// Get User Roles from ATG
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})
	@GetMapping(API_VERSION_1+"/inspection/user/roles")
    public List<String> getUserRoles(@RequestParam String username) { return atgService.getATGUserProfile(username).getOleRoles(); }

	
	@Secured({MachineConstants.ION_CLIENT_GROUP_ROLE})
	@Transactional
	@PostMapping(API_VERSION_1+"/inspection/machine/upsert")
    public RejectInspectionResponse upsertMachinePushFromION(@RequestBody RejectInspectionRequest rejectInspectionRequest) 
	{ 
		//TODO - Need to update the requestBody and method to service to handle call
		inspectionValidator.validateRejectInspectionStatus(rejectInspectionRequest, (long) 4, "Rejecting the inspection.");
		return inspectionService.rejectInspectionById(rejectInspectionRequest);
	}


  @GetMapping(API_VERSION_1+"/testmailpdf")
  public void testEmailWithAttachment() throws JsonProcessingException {

    byte[] minimalPdf = {
        '%', 'P', 'D', 'F', '-', '1', '.', '4', '\n',
        '1', ' ', '0', ' ', 'o', 'b', 'j', '\n',
        '<', '<', '/', 'T', 'y', 'p', 'e', ' ', '/', 'C', 'a', 't', 'a', 'l', 'o', 'g', '/', 'P', 'a', 'g', 'e', 's', ' ', '2', ' ', '0', ' ', 'R', '>', '>', '\n',
        'e', 'n', 'd', 'o', 'b', 'j', '\n',
        '2', ' ', '0', ' ', 'o', 'b', 'j', '\n',
        '<', '<', '/', 'T', 'y', 'p', 'e', ' ', '/', 'P', 'a', 'g', 'e', 's', '/', 'K', 'i', 'd', 's', ' ', '[', '3', ' ', '0', ' ', 'R', ']', '/', 'C', 'o', 'u', 'n', 't', ' ', '1', '>', '>', '\n',
        'e', 'n', 'd', 'o', 'b', 'j', '\n',
        '3', ' ', '0', ' ', 'o', 'b', 'j', '\n',
        '<', '<', '/', 'T', 'y', 'p', 'e', ' ', '/', 'P', 'a', 'g', 'e', '/', 'P', 'a', 'r', 'e', 'n', 't', ' ', '2', ' ', '0', ' ', 'R', '/', 'M', 'e', 'd', 'i', 'a', 'B', 'o', 'x', ' ', '[', '0', ' ', '0', ' ', '6', '1', '2', ' ', '7', '9', '2', ']', '>', '>', '\n',
        'e', 'n', 'd', 'o', 'b', 'j', '\n',
        't', 'r', 'a', 'i', 'l', 'e', 'r', '\n',
        '<', '<', '/', 'R', 'o', 'o', 't', ' ', '1', ' ', '0', ' ', 'R', '/', 'S', 'i', 'z', 'e', ' ', '4', '>', '>', '\n',
        's', 't', 'a', 'r', 't', 'x', 'r', 'e', 'f', '\n',
        '1', '8', '3', '\n',
        '%', '%', 'E', 'O', 'F', '\n'
    };
    emailutil.sendEmailWithAttachmentByteArray(minimalPdf, "HelloWorld.pdf","123", "rkukreja@jlg.com" );
  }

  @GetMapping(API_VERSION_1+"/testmail")
  public void testEmail() throws JsonProcessingException {
    emailutil.sendMailTest();
  }

}
