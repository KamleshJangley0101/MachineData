/**
 * 
 */
package com.jlg.machine.controllers;

import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.jlg.machine.MachineConstants;
import com.jlg.machine.dto.GenericMachineResponseVO;
import com.jlg.machine.services.AtgService;
import com.jlg.machine.util.EmailUtilCore;

/**
 * @author jhines
 *
 * Controller for getting Machine Data using Thingworx.
 */
@RestController
public class CustomerController extends BaseController{

	private static Logger LOG = LoggerFactory.getLogger(CustomerController.class);
		
	@Autowired AtgService atgService;
	@Autowired EmailUtilCore emailUtil;
	
	/** 
	 * This Service is used to get the customer hierarchy by customer number.
	 * 
	 * @api {POST} /machine/api/v1/customer/hierarchy/{customerNumber) Get Customer Hierarchy 
	 * @apiVersion 1.0.1
	 * @apiName Get Customer Hierarchy
	 * @apiGroup Customer
	 * @apiHeader {String}	Authorization Basic Auth unique key
	 * @apiHeader {String}  Content-Type application/json
	 * @apiDescription Used to get the customer hierarchy by customer number.
	 * 
	 * @apiHeaderExample {json} Header 
	 * {
     *  "Authorization": "Basic ZG04ZWxvcGVyOkFkZHJlJCRWQGxpZGF0aW9u"
     * }
     * 
     * @apiParam {String} customerNumber The JLG customer number.
     * 
     *  * @apiSuccessExample Success-Response:
	 * HTTP/1.1 200 OK
	 * {
    "parentCustomer": "10774401",
    "childCustomerList": [
        "10800901",
        "12883901",
        "13535701",
        "17003201"
    ]
}
	 * 
	 * @apiError UnauthorizedActionException Occurs when a user does not have permission to access the feature that was requested. 
	 * @apiError ValidationException Occurs when a validation error condition is met.
	 * @apiError BadRequestException Occurs when an improper calling of this microservice.
	 * @apiError InternalServiceException Occurs when there are issues within the service.
	 * 
	 * @apiErrorExample UnauthorizedActionException:
	 * HTTP/1.1 401 UnAuthorized
	 * {
     *  "errorCode": "MD00004",
     *  "errorSummary": "REQUEST FAILED TO AUTHORIZE CLIENT CREDENTIALS",
     *  "errorCauses": "Invalid Basic Authorization Token provided.",
     *  "errorId": "MD00001",
     *  "service": "Machine Data Service"
     * }
	 * 
     *
	 * @apiErrorExample BadRequestException:
	 * HTTP/1.1 400 Bad Request
	 * {
     *  "errorCode": "MD00003",
     *  "errorSummary": "The request body was not well-formed.",
     *  "errorLink": "MD00003",
     *  "errorId": "oaeZBu4JJPOQ4OQnaAe-kRLYw",
     *  "service": "Machine Data Service"
     * }
     * 
	 * @apiErrorExample DuplicateDBException:
	 * HTTP/1.1 409 Conflict
	 * {
     *  "errorCode": "MD00004",
     *  "errorSummary": "errorMessage",
     *  "errorLink": "MD00003",
     *  "errorId": "oaeZBu4JJPOQ4OQnaAe-kRLYw",
     *  "errorCauses": [
     *   {
     *       "errorSummary": "This CM Serial Number already exists in the provisioning database."
     *   }
     *  ],
     *  "service": "Machine Data Service"
     * }
     * 
     * 
     * @apiErrorExample InternalServiceException
	 * HTTP/1.1 500 Conflict
	 * {
     *  "errorCode": "1540310414871",
     *	"errorSummary": "Internal Machine Data Exception Thrown",
     *  "errorId": "1540310414871",
     *  "errorCauses": [
     *   {
     *     "errorSummary": "Internal Machine Data Exception Thrown. An internal error has occured."
     *   }
     *   ],
     *  "service": "Machine Data Service"
	 * }
	 * 
	 */
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
	@RequestMapping(value = API_VERSION_1+"/customer/hierarchy/{customerNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> getCustomerHierarchy(@PathVariable String customerNumber) throws JSONException
    {
		
		LOG.info("Start - getCustomerHierarchy");		
		GenericMachineResponseVO response = atgService.getCustomerHierarchyByCustomerNumber(customerNumber);
		LOG.info("End - getCustomerHierarchy");	
		return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }
	
	@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.PCS_CLIENT_GROUP_ROLE})
	@RequestMapping(value = API_VERSION_2+"/customer/hierarchy/{customerNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<String> getCustomerHierarchyV2(@PathVariable String customerNumber) throws JSONException
    {
		
		LOG.info("Start - getCustomerHierarchy");		
		GenericMachineResponseVO response = atgService.getCustomerHierarchyByCustomerNumberV2(customerNumber);
		LOG.info("End - getCustomerHierarchy");		
		return new ResponseEntity<String>(response.getJsonResponse(), response.getStatus());
    }

}
