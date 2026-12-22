/**
 *
 */
package com.jlg.machine.controllers;


import java.util.Map;

import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.jlg.machine.MachineConstants;
import com.jlg.machine.config.AKSConfig;
import com.jlg.machine.dto.ChargerIndRequest;
import com.jlg.machine.dto.ChargerIndResponse;
import com.jlg.machine.dto.ConnectionModeRequest;
import com.jlg.machine.dto.ConnectionModeResponse;
import com.jlg.machine.dto.DigitalAccessControlRequest;
import com.jlg.machine.dto.DigitalAccessControlResponse;
import com.jlg.machine.dto.GenericMachineResponseVO;
import com.jlg.machine.dto.GetJLGLocationsResponse;
import com.jlg.machine.dto.MachineFeatureConfigRequest;
import com.jlg.machine.dto.MachineFeatureConfigResponse;
import com.jlg.machine.services.DacEventLogEnrichmentService;
import com.jlg.machine.services.MachineDataService;
import com.jlg.machine.util.EmailUtilCore;
import com.jlg.machine.validators.MachineDataValidator;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * @author jhines
 *
 * Controller for getting Machine Data using Thingworx.
 */
@RestController
public class MachineController extends BaseController {

    private static final Logger LOG = LoggerFactory.getLogger(MachineController.class);

    @Autowired
    MachineDataService mdService;
    @Autowired
    MachineDataValidator machineDataValidator;
    @Autowired
    EmailUtilCore emailUtil;
    @Autowired
    AKSConfig aksConfig;
    @Autowired
    DacEventLogEnrichmentService dacEventLogEnrichmentService;

    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/asset", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> updateAssetPropertyValue(
            HttpEntity<String> httpEntity) throws JSONException {
        LOG.info("Start - updateAssetPropertyValue");
        String jsonBodyRequest = httpEntity.getBody();
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getClusterUri() + "/transact/update/asset", aksConfig.getClusterAppKey());
        LOG.info("End - updateAssetPropertyValue");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/locations", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<GetJLGLocationsResponse> getJLGLocations() {
        LOG.info("Start - getJLGLocations");
        return new ResponseEntity<GetJLGLocationsResponse>(new GetJLGLocationsResponse(MachineConstants.LOCATIONS),
                HttpStatus.OK);
    }

    /*
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/aliases", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> getAliases(HttpEntity<String> httpEntity) {
      LOG.info("Start - getAliases");
      String jsonBodyRequest = httpEntity.getBody();
      GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
          aksConfig.getClusterUri() + "/transact/aliases", aksConfig.getClusterAppKey());
      LOG.info("End - getAliases");
      return new ResponseEntity<>(response.getJsonResponse(), response.getStatus());
    }
    */

    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/count", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> getMachineCountByCustomer(@RequestParam String customerNumber) {
        GenericMachineResponseVO response = mdService.getMachineCountByCustomerFromQAPI(customerNumber);
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }
    
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/legend", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> getLegend(@RequestParam String[] cns) {
        GenericMachineResponseVO response = mdService.getLegendFromQAPI(cns);
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }
    
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/sites", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> getSites(HttpEntity<String> httpEntity) {
        LOG.info("Start - getSites");
        String jsonBodyRequest = httpEntity.getBody();
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getQapiUri() + "/ole/api/v1/sites", aksConfig.getQapiAppKey());
        LOG.info("End - getSites");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/search", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> searchMachines(HttpEntity<String> httpEntity) {
        LOG.info("Start - searchMachines");
        String jsonBodyRequest = httpEntity.getBody();
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getQapiUri() + "/ole/api/v1/machines", aksConfig.getQapiAppKey());
        String responseJson = response.getJsonResponse();
        if (response.getStatus() != null && response.getStatus().is2xxSuccessful()) {
            responseJson = dacEventLogEnrichmentService.enrichWithUserProfiles(responseJson);
        }
        LOG.info("End - searchMachines");
        return new ResponseEntity<String>(responseJson, response.getStatus());
    }

    @RequestMapping(value = API_VERSION_1 + "/auth/check", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> csrAuthCheck(HttpEntity<String> httpEntity,
                                                             @RequestHeader(value = "appKey", required = true) String appKey) {
        LOG.info("Start - csrAuthCheck");
        String jsonBodyRequest = httpEntity.getBody();
        machineDataValidator.validateCSRProcessorAuth(appKey);
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getCertmgrUri() + "/api/v1/auth/check", aksConfig.getCertmgrAppKey());
        LOG.info("End - csrAuthCheck");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/ext/ingest", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> externalIngest(HttpEntity<String> httpEntity) {
        LOG.info("Start - externalIngestv1");
        String jsonBodyRequest = httpEntity.getBody();
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getCertmgrUri() + "/api/v1/ext/ingest", aksConfig.getCertmgrAppKey());
        LOG.info("End - externalIngest");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

	  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
	  @RequestMapping(value = API_VERSION_2 + "/ext/ingest", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	  public @ResponseBody ResponseEntity<String> externalIngestV2(HttpEntity<String> httpEntity) {
	    LOG.info("Start - externalIngestv2");
	    String jsonBodyRequest = httpEntity.getBody();
	    GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
	        aksConfig.getCertmgrUri() + "/api/v2/ext/ingest", aksConfig.getCertmgrAppKey());
	    LOG.info("End - externalIngest");
	    return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
	  }
  
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/ext/interlock", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> externalInterlock(HttpEntity<String> httpEntity) {
        LOG.info("Start - externalInterlock");
        String jsonBodyRequest = httpEntity.getBody();
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getCertmgrUri() + "/api/v1/ext/interlock", aksConfig.getCertmgrAppKey());
        LOG.info("End - externalInterlock");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/ext/validate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> externalValidate(HttpEntity<String> httpEntity) {
        LOG.info("Start - externalValidate");
        String jsonBodyRequest = httpEntity.getBody();
        GenericMachineResponseVO response = mdService.externalValidate(jsonBodyRequest);
        LOG.info("End - externalValidate");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }
    

    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/event/customer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> eventCustomer(HttpEntity<String> httpEntity) {
        LOG.info("Start - eventCustomer");
        String jsonBodyRequest = httpEntity.getBody();
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getOrbitalUri() + "/event/customer", aksConfig.getOrbitalAppKey());
        LOG.info("End - eventCustomer");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }
    
    // OTA - Commander Endpoints Starts-----------------------------------
    
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/ota/download", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> otaDownload(@RequestBody String jsonBodyRequest) {
        LOG.info("Start - otaDownload");        
        LOG.info("Request otaDownload: "+ jsonBodyRequest);
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getCommanderUri() + "/command/ota/download", aksConfig.getClusterAppKey());
        LOG.info("End - otaDownload");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }
    
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/ota/install", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> otaInstall(@RequestBody String jsonBodyRequest) {
        LOG.info("Start - otaInstall");
        LOG.info("Request otaInstall: "+ jsonBodyRequest);
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getCommanderUri() + "/command/ota/install", aksConfig.getClusterAppKey());
        LOG.info("End - otaInstall");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

  @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
  @RequestMapping(value = API_VERSION_1 + "/ota/trigger", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public @ResponseBody ResponseEntity<String> otaTrigger(@RequestBody String jsonBodyRequest) {
    LOG.info("Start - otaTrigger");
    LOG.info("Request otaTrigger: "+ jsonBodyRequest);
    GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
        aksConfig.getCommanderUri() + "/command/ota/trigger", aksConfig.getClusterAppKey());
    LOG.info("End - otaTrigger");
    return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
  }
    
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/ota/twin/reconnect-est", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> otaDeviceReconnectEstimate(@RequestBody String jsonBodyRequest) {
        LOG.info("Start - otaDeviceReconnectEstimate");
        LOG.info("Request otaDeviceReconnectEstimate: "+ jsonBodyRequest);
        GenericMachineResponseVO response = mdService.exeWebClientRequestPost(jsonBodyRequest,
                aksConfig.getCommanderUri() + "/twin/reconnect-est", aksConfig.getClusterAppKey());
        LOG.info("End - otaDeviceReconnectEstimate");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    /**
     * This service is used to get a Connection Mode estimate for one or more machines.
     *
     * @api {POST} /machine/api/v1/ota/twin/connect-est Get Connection Mode Estimate
     * @apiVersion 1.0.0
     * @apiName Get Connection Mode Estimate
     * @apiGroup OTA
     * @apiHeader {String} Authorization Basic Auth unique key
     * @apiHeader {String} Content-Type application/json
     * @apiDescription Routes a Connection Mode request to the Connected Solutions backend service and returns each machine's estimated time to connect.
     *
     * @apiParamExample {json} Request-Example (/machine/api/v1/ota/twin/connect-est):
     * {
     *     "cn": "23185401",
     *     "machineSnList": [
     *         "X122400072"
     *     ]
     * }
     *
     * @apiSuccessExample Success-Response:
     * HTTP/1.1 200 OK
     * [
     *     {
     *         "sn": "X122400072",
     *         "esttoconnect": "UNKNOWN"
     *     }
     * ]
     *
     * @apiErrorExample Error-Response (e.g. missing cn):
     * HTTP/1.1 400 Bad Request
     * {
     *     "status": 400,
     *     "title": "cn is required."
     * }
     */
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @Operation(summary = "Get Connection Mode estimate",
            description = "Routes a Connection Mode request (cn and machine serial numbers) to the Connected Solutions backend service and returns each machine's sn and esttoconnect.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connection mode estimate returned successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = ConnectionModeResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid request - required field(s) missing",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)) })
    @RequestMapping(value = API_VERSION_1 + "/ota/twin/connect-est", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> connectionModeEstimate(@RequestBody ConnectionModeRequest request) {
        LOG.info("Start - connectionModeEstimate");
        LOG.info("Request connectionModeEstimate: {}", sanitizeForLog(String.valueOf(request)));
        GenericMachineResponseVO response = mdService.getConnectionModeEstimate(request);
        LOG.info("End - connectionModeEstimate");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    // OTA - Commander Endpoints End -------------------------------------

    // DAC - Commander Endpoints Starts -----------------------------------

    /**
     * This service is used to submit a Digital Access Control (DAC) request for one or more machines.
     *
     * @api {POST} /machine/api/v1/dac/request Submit Digital Access Control Request
     * @apiVersion 1.0.0
     * @apiName Submit Digital Access Control Request
     * @apiGroup DAC
     * @apiHeader {String} Authorization Basic Auth unique key
     * @apiHeader {String} Content-Type application/json
     * @apiDescription Routes a Digital Access Control request to the Connected Solutions backend service and returns each machine's request status.
     *
     * @apiParamExample {json} Request-Example (/machine/api/v1/dac/request):
     * {
     *     "userId": "00uh94m39t1slkU092p7",
     *     "source": 3,
     *     "cn": "23455501",
     *     "machineSnList": [
     *         {
     *             "machineSns": [
     *                 "0030008874"
     *             ],
     *             "reqDACLvl": 0
     *         }
     *     ]
     * }
     *
     * @apiSuccessExample Success-Response:
     * HTTP/1.1 200 OK
     * [
     *     {
     *         "serialNumber": "0030008874",
     *         "status": "SUCCESS"
     *     }
     * ]
     *
     * @apiErrorExample Error-Response (per-item failure, still HTTP 200):
     * HTTP/1.1 200 OK
     * [
     *     {
     *         "serialNumber": "0030008874",
     *         "status": "FAILED",
     *         "error": "Provided customer number does not match the customer number in the system for serial number: 0030008874."
     *     }
     * ]
     */
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @Operation(summary = "Submit a Digital Access Control request",
            description = "Routes a Digital Access Control request to the Connected Solutions backend service and returns each serial number's request status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Digital Access Control request processed, check each item's status/error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = DigitalAccessControlResponse.class)))) })
    @RequestMapping(value = API_VERSION_1 + "/dac/request", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> digitalAccessControlRequest(@RequestBody DigitalAccessControlRequest request) {
        LOG.info("Start - digitalAccessControlRequest");
        LOG.info("Request digitalAccessControlRequest: {}", sanitizeForLog(String.valueOf(request)));
        GenericMachineResponseVO response = mdService.getDigitalAccessControlRequest(request);
        LOG.info("End - digitalAccessControlRequest");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    // DAC - Commander Endpoints End -------------------------------------

    // Machine Feature Config - Commander Endpoints Start -----------------

    /**
     * This service is used to get the feature configuration for a single machine.
     *
     * @api {POST} /machine/api/v1/machineconfig Get Machine Feature Configuration
     * @apiVersion 1.0.0
     * @apiName Get Machine Feature Configuration
     * @apiGroup MachineConfig
     * @apiHeader {String} Authorization Basic Auth unique key
     * @apiHeader {String} Content-Type application/json
     * @apiDescription Routes a Machine Feature Configuration request to the Connected Solutions backend service and returns the requested feature flags for the machine.
     *
     * @apiParamExample {json} Request-Example (/machine/api/v1/machineconfig):
     * {
     *     "source": 3,
     *     "cn": "1097801",
     *     "machineSn": "X122400135",
     *     "featureList": [
     *         "DAC",
     *         "ChargingInd"
     *     ]
     * }
     *
     * @apiSuccessExample Success-Response:
     * HTTP/1.1 200 OK
     * {
     *     "machineSn": "X122400135",
     *     "dac": {
     *         "machineDisabled": false,
     *         "platformDisabled": false,
     *         "machinePwrFuncDisabled": true,
     *         "platformPwrFuncDisabled": false,
     *         "creepTransport": false,
     *         "creep": false
     *     },
     *     "chargingInd": {
     *         "supported": false,
     *         "reason": "Charging indicator is not enabled for model: CS550 TEST."
     *     }
     * }
     * @apiErrorExample Error-Response (e.g. missing cn):
     * HTTP/1.1 400 Bad Request
     * {
     *     "status": 400,
     *     "title": "cn is required."
     * } 
     */
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @Operation(summary = "Get Machine Feature Configuration",
            description = "Routes a Machine Feature Configuration request to the Connected Solutions backend service and returns the requested feature flags for the machine.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Machine Feature Configuration returned successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MachineFeatureConfigResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request - required field(s) missing",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)) })
    @RequestMapping(value = API_VERSION_1 + "/machineconfig", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> machineFeatureConfiguration(@RequestBody MachineFeatureConfigRequest request) {
        LOG.info("Start - machineFeatureConfiguration");
        LOG.info("Request machineFeatureConfiguration: {}", sanitizeForLog(String.valueOf(request)));
        GenericMachineResponseVO response = mdService.getMachineFeatureConfiguration(request);
        LOG.info("End - machineFeatureConfiguration");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    // Machine Feature Config - Commander Endpoints End -------------------

    // Charger Indicator - Commander Endpoints Start ----------------------

    /**
     * This service is used to submit a Charger Indicator control request for one or more machines.
     *
     * @api {POST} /machine/api/v1/chargerind/request Submit Charger Indicator Request
     * @apiVersion 1.0.0
     * @apiName Submit Charger Indicator Request
     * @apiGroup ChargerIndicator
     * @apiHeader {String} Authorization Basic Auth unique key
     * @apiHeader {String} Content-Type application/json
     * @apiDescription Routes a Charger Indicator control request to the Connected Solutions backend service and returns each machine's request status.
     *
     * @apiParamExample {json} Request-Example (/machine/api/v1/chargerind/request):
     * {
     *     "userId": "tharris@jlg.com",
     *     "source": 3,
     *     "cn": "1097801",
     *     "machineSnList": [
     *         "M130019600",
     *         "M130019607"
     *     ],
     *     "chrgrIndCtrlReq": 1
     * }
     *
     * @apiSuccessExample Success-Response:
     * HTTP/1.1 200 OK
     * {
     *     "results": [
     *         {
     *             "serialNumber": "X122400102",
     *             "status": "SUCCESS"
     *         },
     *         {
     *             "serialNumber": "X122400083",
     *             "status": "SUCCESS"
     *         }
     *     ]
     * }
     */
    @Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})
    @Operation(summary = "Submit a Charger Indicator request",
            description = "Routes a Charger Indicator control request to the Connected Solutions QAPI Commander service and returns each machine's request status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Charger Indicator request processed successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ChargerIndResponse.class))) })
    @RequestMapping(value = API_VERSION_1 + "/chargerind/request", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> chargerIndicatorRequest(@Valid @RequestBody ChargerIndRequest request) {
        LOG.info("Start - chargerIndicatorRequest");
        LOG.info("Request chargerIndicatorRequest: {}", sanitizeForLog(String.valueOf(request)));
        GenericMachineResponseVO response = mdService.getChargerIndRequest(request);
        LOG.info("End - chargerIndicatorRequest");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    // Charger Indicator - Commander Endpoints End ------------------------

    // DAC - Commander Endpoints End -------------------------------------    

    // APIM Endpoints - Starts -------------------------------------------

    @Secured({MachineConstants.CLEARSKY_APIM_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/equipmentData/v4/Pro", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getEquipmentEventsApim(HttpServletRequest request,
                                                     @RequestHeader(value = "x-jlg-forwardheaders", required = false) String jlgForwardHeaders,
                                                     @RequestHeader Map<String, String> headers) {
        String query = request.getQueryString();
        LOG.info("Start - getEquipmentEvents, jlgForwardHeaders = " + jlgForwardHeaders);
        GenericMachineResponseVO response = mdService.getEquipmentEventsApim(query, jlgForwardHeaders, headers);
        LOG.info("End - getEquipmentEvents - status " + response.getStatus());
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    @Secured({MachineConstants.CLEARSKY_APIM_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/iso/current", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getIsoCurrentApim(HttpServletRequest request,
                                                @RequestHeader(value = "x-jlg-forwardheaders", required = false) String jlgForwardHeaders,
                                                @RequestHeader Map<String, String> headers) {
        LOG.info("Start - getIsoCurrent, jlgForwardHeaders = " + jlgForwardHeaders);
        String query = request.getQueryString();
        GenericMachineResponseVO response = mdService.getIsoCurrentApim(query, jlgForwardHeaders, headers);
        LOG.info("End - getIsoCurrent");
        return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

    @Secured({MachineConstants.CLEARSKY_APIM_GROUP_ROLE})
    @RequestMapping(value = API_VERSION_1 + "/mock", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getMockResponseApim(HttpServletRequest request,
                                                  @RequestHeader(value = "x-jlg-forwardheaders", required = false) String jlgForwardHeaders,
                                                  @RequestHeader Map<String, String> headers) {
        LOG.info("Start - getMockResponse, jlgForwardHeaders = " + jlgForwardHeaders);
        String query = request.getQueryString();
        LOG.info("query = " + query);
        for (Map.Entry<String, String> entry : headers.entrySet())
        	LOG.info("Key = " + entry.getKey() + ", Value = " + entry.getValue());

        LOG.info("End - getMockResponse");
        return new ResponseEntity<String>("{ \"message\" : \"You got Mocked!\" }", HttpStatus.OK);
    }

    // APIM Endpoints - Ends ------------------------------------------------

    private String sanitizeForLog(String input) {
        if (input == null) {
            return null;
        }
        return input.replace('\n', '_').replace('\r', '_');
    }

}
