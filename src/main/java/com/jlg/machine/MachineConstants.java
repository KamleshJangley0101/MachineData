package com.jlg.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.jlg.machine.dto.JLGLocation;

@Component
public class MachineConstants {

	//APPLICATIONS
	public static final String APP_NAME = "GATEWAY_MACHINE_DATA";
    public static final String OLE_APP = "OLE_APP";
    
    //ROLES
    public static final String OLE_ADMIN_GROUP = "OLE_ADMIN_GRP";
    public static final String OLE_ADMIN_GROUP_ROLE = "ROLE_OLE_ADMIN_GRP";
    public static final String OLE_CLIENT_GROUP = "OLE_CLIENT_GRP";
    public static final String OLE_CLIENT_GROUP_ROLE = "ROLE_OLE_CLIENT_GRP";
    public static final String ODC_CLIENT_GROUP = "ODC_CLIENT_GRP";
    public static final String ODC_CLIENT_GROUP_ROLE = "ROLE_ODC_CLIENT_GRP";
    public static final String PCS_CLIENT_GROUP = "PCS_CLIENT_GRP";
    public static final String PCS_CLIENT_GROUP_ROLE = "ROLE_PCS_CLIENT_GRP";
    public static final String CLEARSKY_MOBILE_GROUP = "CSM_ADMIN_GRP";
    public static final String CLEARSKY_MOBILE_GROUP_ROLE = "ROLE_CSM_ADMIN_GRP";
    public static final String CLEARSKY_MOBILE_CLIENT_GROUP = "CSM_CLIENT_GRP";
    public static final String CLEARSKY_APIM_GROUP = "CS_APIM_GRP";
    public static final String CLEARSKY_APIM_GROUP_ROLE = "ROLE_CS_APIM_GRP";
    public static final String ION_CLIENT_GROUP = "ION_CLIENT_GRP";
    public static final String ION_CLIENT_GROUP_ROLE = "ROLE_ION_CLIENT_GRP";
    public static final String SHIPPENSBURG_GROUP = "SHIPPENSBURG_GRP";
    public static final String SHIPPENSBURG_GROUP_ROLE = "ROLE_SHIPPENSBURG_GRP";
    public static final String AUSA_GROUP = "AUSA_GRP";
    public static final String AUSA_GROUP_ROLE = "ROLE_AUSA_GRP";

    // Equipment Status Values
    public static final String STATUS_FULL = "Full";
    public static final String STATUS_MID = "Mid";
    public static final String STATUS_LOW = "Low";
    
    // Thingworx Data Table Names
    public static final String OLE_CONFIG = "OLE_CONFIG";
    public static final String OLE_CONFIG_DETAILS = "OLE_CONFIG_DETAILS";
    public static final String OLE_ID = "OLE_ID";
    public static final String OLE_DETAILS_ID = "OLE_DETAILS_ID";
    
    
    // Service Name 	
 	public static final String MACHINE_DATA_SERVICE = "Machine Data MicroService";
 	public static final String STORAGE_SERVICE = "Storage Management MicroService";
 	public static final String INSPECTION_SERVICE = "Inspection Service";

 	public static final String MAKE_JLG = "JLG";
 	
 	public static final String ODC_TCU_SERIAL = "GJUC617350222";
 	
 	// Redis
 	public static final String JLG_MODELS_REDIS = "JLG_MODELS";
 	
	public static final Map<Integer, String> ERROR_MESSAGES = initErrorMessagesMap();
     private static Map<Integer, String> initErrorMessagesMap() {
         Map<Integer, String> map = new HashMap<>();
         map.put(1, "This service method requires a trusted token to be passed in the header. Please make the correction or contact the OLE Development Team to obtain one.");
         map.put(2, "Control Software not found with cID = %s");
         map.put(3, "The request parameters failed while being processed.");
         map.put(4, "Error trying to create access token. UserId: %s.");
         map.put(5, "Audit Request not found with transactionId = %s.");
         map.put(6, "Firmware Progress not found with deviceId = %s.");
         map.put(7, "Remote Analyzer data not found with deviceId = %s.");
         map.put(8, "Device not found with deviceId = %s.");
         return Collections.unmodifiableMap(map);
     }
     
     public static final Map<Integer, String> VALIDATION_MESSAGES = initValidationMessagesMap();
     private static Map<Integer, String> initValidationMessagesMap() {
         Map<Integer, String> map = new HashMap<>();
         map.put(1, "GET CONTROL SOFTWARE BY ID HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s.    ControlId: %s."); 
         map.put(2, "GET DEVICE BY SERIAL NUMBER HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s.    SerialNumber: %s.");
         map.put(3, "REQUEST DEVICE DOWNLOAD BY DEVICE ID HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s.    DeviceId: %s.");
         map.put(4, "GET AUDIT REQUEST HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s.    TransactionId: %s."); 
         map.put(5, "REQUEST REMOTE ANALYZER DATA REFRESH BY DEVICE ID AND CATEGORYIDS HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s.    DeviceId: %s. CategoryIds: %s.");
         map.put(6, "REQUEST FIRMWARE UPDATE BY DEVICE ID AND PROGRESS ID HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s.    DeviceId: %s. ProgressIds: %s.");
         map.put(7, "REQUEST FROM ODC WITH RAR DATA HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING OR INVALID: %s.    ActionStatusId: %s.");
         map.put(8, "UPDATE MACHINE DATA HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING OR INVALID: %s.    CustomerNumber: %s. SerialNumber: %s .");
         map.put(9, "UPDATE MACHINE DATA HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING OR INVALID: Customer Number.");
         map.put(10, "UPDATE MACHINE DATA HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING OR INVALID: Serial Number.");
         map.put(11, "UPDATE MACHINE DATA HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING OR INVALID: No valid fields were passed in to be updated.");
         map.put(12, "CM CAPTURE HAS FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s. CM Item Number: %s. CM Serial Number: %s.");
         map.put(13, "STORAGE REQUEST FAILED.    Reason: REQUIRED FIELD/S ARE MISSING: %s.    File: %s.");
         map.put(14, "STORAGE REQUEST FAILED.    Reason: REQUIRED FIELD/S ARE MISSING: %s.    FileName: %s.");
         map.put(15, "UPDATE INSPECTION ITEM DETAILS REQUEST FAILED. Reason: REQUIRED FIELD IS MISSING: %s.    Inspection Item Detail Id: %s.");
         map.put(16, "INSERT INSPECTION ITEM DETAIL COMMENT REQUEST FAILED. Reason: REQUIRED FIELD/S ARE MISSING: %s.    Inspection Item Detail Id: %s.  Username: %s. Comment: %s.");
         map.put(17, "GET INSPECTION STATUS AUDIT REQUEST FAILED. Reason: REQUIRES inspectionStatusAuditId or inspectionId. Neither were passed in request.");
         map.put(18, "STORAGE REQUEST FAILED.    Reason: REQUIRED FIELD/S ARE MISSING: %s.    InspectionId: %s.");
         map.put(19, "PARTS MANUAL SEARCH BY BRAND FAILED. Reason: Brand must be one of these values - JLG, HINOWA, AUSA. brand: %s.");         
         return Collections.unmodifiableMap(map);
     }
     
     public static final Map<String, String> UPDATE_MACHINE_FIELDS_MAP_V1 = initUpdateMachineFieldsMapV1();
     private static Map<String, String> initUpdateMachineFieldsMapV1() {
         Map<String, String> map = new HashMap<>();         
         map.put("platformHeightLimit", "PlatformHeightLimit");
         map.put("company", "company");         
         return Collections.unmodifiableMap(map);
     }

     public static final List<JLGLocation> LOCATIONS = initLocationList();
     private static List<JLGLocation> initLocationList() {
    	List<JLGLocation> locations = new ArrayList<JLGLocation>();
    	locations.add(new JLGLocation("14559 Industry Drive Hagerstown, MD 21742", "Service Center", 39.717090, -77.722610));
 		locations.add(new JLGLocation("4140 W Frehner Road North Las Vegas, NV 89030", "Parts Distribution Center", 36.234110, -115.114150));
 		locations.add(new JLGLocation("3501 N 35th St Terre Haute, IN 47804", "Used Equipment Center", 39.717090, -77.722610));
 		locations.add(new JLGLocation("1 McNelius Court Villa Rica, GA 30170", "Used Equipment Center", 33.732380, -84.901400));
 		locations.add(new JLGLocation("3771 Pleasant Grove Rd Warfordsburg, PA 17267", "Used Equipment Center", 39.858290, -78.195640));
 		locations.add(new JLGLocation("221 Success Drive McConnellsburg, PA 17233", "Sales", 39.919697, -77.991187));
 		locations.add(new JLGLocation("13712 Crayton Blvd. Hagerstown, MD 21742-2386", "Sales", 39.688759, -77.730959));
 		locations.add(new JLGLocation("600 East Chestnut Street Orrville, OH 44667-1951", "Manufacturing, Parts Distribution, Engineering Test Center", 40.8379042, -81.7589014));
 		locations.add(new JLGLocation("13224 Fountain Head Plaza Hagerstown, MD 21742", "Service Center", 39.717090, -77.722610));
 		locations.add(new JLGLocation("3625 Eastex Freeway Houston, TX 77026", "Service Center", 29.7993067, -95.3391982));
 		locations.add(new JLGLocation("1080 Hykes Road Greencastle, PA 17225", "Office", 39.737551, -77.742111));
 		locations.add(new JLGLocation("1 JLG Drive McConnellsburg, PA 17233-9533", "World Headquarters, Manufacturing, Customer Support", 39.928812, -77.981379));
 		locations.add(new JLGLocation("15276 Molly Pitcher Highway Greencastle, PA 17225", "Office", 39.727629, -77.7245));
 		locations.add(new JLGLocation("690 South Oakland Ave Port Washington, WI 53074-2255", "Supply Chain", 43.383649, -87.884885));
 		locations.add(new JLGLocation("225 NorthPark Drive Rock Hill, SC 29730-4202", "Service Center", 34.909109, -81.052437));
 		locations.add(new JLGLocation("253 Success Drive McConnellsburg, PA 17233-9502", "Jerr-Dan Facility", 39.919697, -77.991187));
 		locations.add(new JLGLocation("450 Sunnyside Road Bedford, PA 15522-8601", "Used Equipment Center", 40.022609, -78.4862705));
 		locations.add(new JLGLocation("560 Walnut Bottom Road Shippensburg, PA 17257-9604", "Executive Offices", 40.069179, -77.444803));
 		locations.add(new JLGLocation("441 Weber Lane Bedford, PA 15522-7717", "Equipment Reconditioning Center", 40.0477632, -78.51194));	
 		return locations;
     }
     
     public static final Map<String, String> STORAGE_FILE_TYPES = initStorageFileTypes();
     private static Map<String, String> initStorageFileTypes() {
         Map<String, String> map = new HashMap<>();
         map.put("jpeg", "image/jpeg");
         map.put("jpg", "image/jpeg");
         map.put("gif", "image/gif");   
         map.put("png", "image/png");
         map.put("pdf", "application/pdf");
         map.put("txt", "text/plain");
         map.put("csv", "text/csv");
         map.put("xlsx", "application/vnd.ms-excel");
         map.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
         map.put("ppt", "application/vnd.ms-powerpoint");
         return Collections.unmodifiableMap(map);
     }	
     
     public static final Map<String, String> INSPECTION_PAGINATION_SORT_FIELDS = initInspectionPaginationSortFields();
     private static Map<String, String> initInspectionPaginationSortFields() {
         Map<String, String> map = new HashMap<>();
         map.put("inspectionId", "i.inspection_id");
         map.put("inspectionStatusName", "ins.inspection_status_name");
         map.put("serialNumber", "ms.serial_number");   
         map.put("customerAssetNumber", "ms.customer_asset_number");
         map.put("modelName", "ms.model_name");
         map.put("makeName", "ms.make_name");
         map.put("shipToNumber", "ms.ship_to_number");
         map.put("location", "ms.department");
         map.put("xaStatus", "ms.machine_status");
         map.put("customerNumber", "ms.customer_number");
         map.put("customerName", "ms.customer_name");
         map.put("inspectorUsername", "inspector_username");
         return Collections.unmodifiableMap(map);
     }	
}
