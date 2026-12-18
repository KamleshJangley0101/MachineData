package com.jlg.machine.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.jlg.machine.MachineConstants;
import com.jlg.machine.dto.HealthCheckResponseVO;
import com.jlg.machine.services.HealthCheckService;

@RestController
public class HealthCheckController {
  @Autowired
  HealthCheckService healthCheckService;

	/**
	 * This Service is used to perform a health check on downstream backend
	 * services.
	 *
	 * @api {GET} /checkHealth Check Health
	 * @apiVersion 1.0.0
	 * @apiName Machine Health Check Service
	 * @apiHeader {String} Authorization Basic Auth unique key
	 * @apiDescription Used to check the health of the ATG, Okta, and ClearSky
	 *                 Cluster services.
	 * @apiSuccessExample Success-Response: HTTP/1.1 200 OK
	 *                    [
		*                    { "service": "ATG", "available": "true" },
		*                    { "service": "ClearSky QAPI", "available": "true" }
	 *                    ]
	 */

	@Secured({ MachineConstants.OLE_ADMIN_GROUP_ROLE })
	@RequestMapping(value = "/checkHealth", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<List<HealthCheckResponseVO>> checkHealth() {
    List<HealthCheckResponseVO> responseList = healthCheckService.checkAllHealthEndpoints();
    return new ResponseEntity<>(responseList, HttpStatus.OK);
	}
}
