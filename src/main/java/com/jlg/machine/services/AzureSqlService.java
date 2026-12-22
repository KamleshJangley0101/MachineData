package com.jlg.machine.services;

import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.jlg.inspection.dto.DefectTree;
import com.jlg.inspection.dto.GetInspection;
import com.jlg.inspection.dto.GetInspectionTotals;
import com.jlg.inspection.dto.GetInspectionsRowMapper;
import com.jlg.inspection.dto.GetInspectionsRowMapperV2;
import com.jlg.inspection.dto.GetItemDetailCommentRowMapper;
import com.jlg.inspection.dto.GetPartsSerialRowMapper;
import com.jlg.inspection.dto.InspectionAuditLog;
import com.jlg.inspection.dto.InspectionItemDetailComment;
import com.jlg.inspection.dto.InspectionPlanItemByPlanId;
import com.jlg.inspection.dto.MachineInspectionItemDetail;
import com.jlg.inspection.dto.PartsManual;
import com.jlg.machine.MachineConstants;
import com.jlg.machine.dto.PDIMachine;
import com.jlg.machine.dto.PDIMachineConfig;

@Service
public class AzureSqlService {
	
	private final DataSource dataSource;
	private static Logger LOG = LoggerFactory.getLogger(AzureSqlService.class);
	
	@Autowired JdbcTemplate jdbcTemplate;
	
	
	public AzureSqlService(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public InspectionAuditLog exec_sp_AddUpdatePDIMachines(PDIMachine pdiMachineWConfig) {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_Add_Update_PDI_Machines");
		StringBuffer configurationSB = new StringBuffer("");
		for (PDIMachineConfig config : pdiMachineWConfig.getAConfiguration())
		{
			configurationSB.append(config.getClassCodeDescription()+", ");
		}
		// Remove the last 2 characters to account for the extra comma space
		configurationSB.delete(configurationSB.length() - 2, configurationSB.length());
		
		SqlParameterSource in = new MapSqlParameterSource()
			.addValue("p_serial_number", pdiMachineWConfig.getSerialNumber())
			.addValue("p_customer_asset_number", pdiMachineWConfig.getCustomerAssetNumber())
			.addValue("p_purchase_order", "") //TODO Confirm with Travis Mellot we won't be using this to remove hold in XA on completed inspections.
			.addValue("p_model_name", pdiMachineWConfig.getModelName())
			.addValue("p_ship_to_number", pdiMachineWConfig.getShipToNumber())
			.addValue("p_department", pdiMachineWConfig.getDepartment())
			.addValue("p_product_code", pdiMachineWConfig.getProductCode())
			.addValue("p_machine_status", pdiMachineWConfig.getMachineStatus())
			.addValue("p_customer_number", pdiMachineWConfig.getCustomerNumber())
			.addValue("p_customer_name", pdiMachineWConfig.getCustomerName())
			.addValue("p_configuration", configurationSB.toString())
			.addValue("p_currentwarehouse_id", pdiMachineWConfig.getCurrentWarehouseID())
			.addValue("p_available_to_ship_date", pdiMachineWConfig.getCustomerAvailableToShipDate());
		jdbcCall.returningResultSet("rs_addUpdatePDIMachines", (rs, rowNum) -> {
			InspectionAuditLog log = new InspectionAuditLog();
			log.setLog_id(rs.getLong("log_id"));
			log.setSerial_number(rs.getString("serial_number"));
			log.setLog_message(rs.getString("log_message"));
			log.setLog_error_code(rs.getString("log_error_code"));
			log.setLog_timestamp(rs.getTimestamp("log_timestamp"));			
		    return log;
		});
		Map<String, Object> out = jdbcCall.execute(in);
		
		@SuppressWarnings("unchecked")
		List<InspectionAuditLog> inspectionAuditLogs = (List<InspectionAuditLog>) out.get("rs_addUpdatePDIMachines");
		return inspectionAuditLogs.get(0);
	}
	
	public List<MachineInspectionItemDetail> exec_sp_GetInspectionItemDetailsByInspId(Long inspectionId) {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_GetInspectionItemDetailsByInspectionId");
		SqlParameterSource in = new MapSqlParameterSource()
				.addValue("p_inspection_id", inspectionId);
		jdbcCall.returningResultSet("rs_getInspectionbyid", (rs, rowNum) -> {
			MachineInspectionItemDetail inspectionItemDetail = new MachineInspectionItemDetail();
			inspectionItemDetail.setInspectionItemDetailId(rs.getLong("inspection_item_detail_id"));
			inspectionItemDetail.setDescription(rs.getString("description"));
			inspectionItemDetail.setStatus(rs.getString("name"));
			inspectionItemDetail.setStatusId(rs.getLong("inspection_item_status_id"));
			inspectionItemDetail.setSequence(rs.getLong("sequence"));
			inspectionItemDetail.setDefectCompositeCode(rs.getString("defect_composite_code"));
			inspectionItemDetail.setImageName(rs.getString("inspection_item_detail_img_name"));
			if(StringUtils.isBlank(inspectionItemDetail.getImageName())) {
				inspectionItemDetail.setIsAttachedImage(0);
			}else {
				inspectionItemDetail.setIsAttachedImage(1);
			}			
			inspectionItemDetail.setInputValue(rs.getString("inspection_item_detail_input_value"));
			inspectionItemDetail.setInspectionItemId(rs.getLong("inspection_item_id"));
			inspectionItemDetail.setIsInputRequired(rs.getString("input_required_flag"));
			inspectionItemDetail.setIsImageRequired(rs.getString("image_required_flag"));  
		    return inspectionItemDetail;
		});
		Map<String, Object> out = jdbcCall.execute(in);	
		
		@SuppressWarnings("unchecked")
		List<MachineInspectionItemDetail> machineInspectionItemDetails = (List<MachineInspectionItemDetail>) out.get("rs_getInspectionbyid");
		return machineInspectionItemDetails;
	}
	
	public List<MachineInspectionItemDetail> exec_sp_GetMachineDetailsSlimByInspId(Long inspectionId) {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_GetMachineDetailsSlimByInspectionId");
		SqlParameterSource in = new MapSqlParameterSource()
				.addValue("p_inspection_id", inspectionId);
		jdbcCall.returningResultSet("rs_getMachineSlimByInspId", (rs, rowNum) -> {
			MachineInspectionItemDetail inspectionItemDetail = new MachineInspectionItemDetail();
			inspectionItemDetail.setInspectionItemDetailId(rs.getLong("inspection_item_detail_id"));
			inspectionItemDetail.setDescription(rs.getString("description"));
			inspectionItemDetail.setStatus(rs.getString("name"));
			inspectionItemDetail.setStatusId(rs.getLong("inspection_item_status_id"));
			inspectionItemDetail.setSequence(rs.getLong("sequence"));
			inspectionItemDetail.setDefectCompositeCode(rs.getString("defect_composite_code"));
			inspectionItemDetail.setImageName(rs.getString("inspection_item_detail_img_name"));			
		    return inspectionItemDetail;
		});
		Map<String, Object> out = jdbcCall.execute(in);	
		
		@SuppressWarnings("unchecked")
		List<MachineInspectionItemDetail> machineInspectionItemDetails = (List<MachineInspectionItemDetail>) out.get("rs_getMachineSlimByInspId");
		return machineInspectionItemDetails;
	}
	
	public GetInspectionTotals exec_sp_GetInspectionTotalsById(Long inspectionId) {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_GetInspectionTotalsById");
		SqlParameterSource in = new MapSqlParameterSource()
				.addValue("p_inspection_id", inspectionId);
		jdbcCall.returningResultSet("rs_getInspectionTotalsById", (rs, rowNum) -> {
			GetInspectionTotals total = new GetInspectionTotals();
			total.setPass_count(rs.getLong("pass_count"));
			total.setReject_count(rs.getLong("reject_count"));
			total.setNa_count(rs.getLong("na_count"));
			total.setActive_count(rs.getLong("active_count"));	
			total.setCorrected_count(rs.getLong("corrected_count"));
		    return total;
		});
		Map<String, Object> out = jdbcCall.execute(in);	
		
		@SuppressWarnings("unchecked")
		List<GetInspectionTotals> totals = (List<GetInspectionTotals>) out.get("rs_getInspectionTotalsById");
		return totals.get(0);
	}
	
	public Integer exec_sp_CreateNewInspectionForExistingMachine(String serialNumber) {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_CreateNewInspectionForExistingMachine").declareParameters(new SqlParameter("p_serial_number", Types.VARCHAR),new SqlOutParameter("p_new_inspection_id", Types.INTEGER));
		SqlParameterSource in = new MapSqlParameterSource()
			.addValue("p_serial_number", serialNumber);		
		Map<String, Object> out = jdbcCall.execute(in);
		return (Integer) out.get("p_new_inspection_id");
	}
	
	public Integer exec_sp_CleanUpOlderInspections() {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_CleanUpOlderInspections").declareParameters(new SqlOutParameter("p_statusCode", Types.INTEGER));		
		Map<String, Object> out = jdbcCall.execute();
		return (Integer) out.get("p_statusCode");
	}
	
	public List<GetInspection> getInspectionsByFilters(String locationCodes, String inspectionStatusIds, String serialNumber)
	{
		StringBuffer sqlSB = new StringBuffer("SELECT i.inspection_id, ins.inspection_status_name, ms.serial_number, ms.customer_asset_number, ms.model_name, ms.make_name, ms.ship_to_number, ms.department,"
				+ " ms.machine_status, ms.customer_number, ms.customer_name, ms.configuration FROM [inspection].[inspections] AS i INNER JOIN [inspection].[inspection_status] AS ins"
				+ " ON i.inspection_status_id = ins.inspection_status_id INNER JOIN inspection.machines AS ms ON i.serial_number = ms.serial_number WHERE ");
		boolean haveLocation = false;
		boolean haveSerialNumber = false;
		if (StringUtils.isNotBlank(serialNumber))
		{
			sqlSB.append("i.serial_number = '"+serialNumber+"'");
			haveSerialNumber = true;
		}
		
		if (StringUtils.isNotBlank(locationCodes))
		{
			if(haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			
			haveLocation = true;
			String[] locationCodesSA = locationCodes.split(",");
			
			if (locationCodesSA.length == 1)
			{
				sqlSB.append("i.location_code = '"+locationCodes+"'");	
			}
			else
			{
				sqlSB.append("i.location_code in (");			
				
				for (int i = 0; i < locationCodesSA.length; i++)
				{
					if (i == locationCodesSA.length - 1) 
					{
						//Last element, don't append comma
						sqlSB.append("'"+locationCodesSA[i]+"')");
		            } else 
		            {
		                sqlSB.append("'"+locationCodesSA[i]+"',");
		            }
				}	
			}
		}
		
		if (StringUtils.isNotBlank(inspectionStatusIds))
		{
			if(haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			
			String[] inspectionStatusIdsSA = inspectionStatusIds.split(",");			
			if (inspectionStatusIdsSA.length == 1)
			{
				sqlSB.append("i.inspection_status_id = "+inspectionStatusIds+"");	
			}
			else
			{
				sqlSB.append("i.inspection_status_id in ("+inspectionStatusIds+")");	
			}
			
		}
		else
		{
			//No Inspection Status Ids were passed in, do not return Incomplete Inspections which is statusId = 5
			if(haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			sqlSB.append("i.inspection_status_id <> 5");				
		}
		
		sqlSB.append(" ORDER BY ins.inspection_status_name asc");
		
		LOG.info(sqlSB.toString());
	
		List<GetInspection> inspections =  jdbcTemplate.query(sqlSB.toString(), new GetInspectionsRowMapper());
		return inspections;
	}
	
	public List<GetInspection> getInspectionsByFiltersWithPagination(String locationCodes, 
																	 String inspectionStatusIds, 
																	 String serialNumber, 
																	 String pageNumber, 
																	 String pageSize,
																	 String sortByField, 
																	 String sortDirection)
	{
		StringBuffer sqlSB = new StringBuffer("SELECT i.inspection_id, ins.inspection_status_name, ms.serial_number, ms.customer_asset_number, ms.model_name, ms.make_name, ms.ship_to_number, ms.department,"
				+ " ms.machine_status, ms.customer_number, ms.customer_name, ms.configuration, i.inspection_completed_date AS approved_date,"
				+ "(SELECT TOP (1) inspector_username FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 2 ORDER BY status_modified_date DESC) AS inspector_username, "
				+ "(SELECT TOP (1) auditor_username FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 3 ORDER BY status_modified_date DESC) AS approved_auditor_username, "
				+ "(SELECT TOP (1) auditor_username FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 4 ORDER BY status_modified_date DESC) AS rejected_auditor_username, "
				+ "(SELECT TOP (1) status_modified_date FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 4 ORDER BY status_modified_date DESC) AS rejected_date, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 1) AS pass_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 2) AS reject_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 3) AS na_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 4) AS active_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 5) AS corrected_count "
				+ " FROM [inspection].[inspections] AS i INNER JOIN [inspection].[inspection_status] AS ins"
				+ " ON i.inspection_status_id = ins.inspection_status_id INNER JOIN inspection.machines AS ms ON i.serial_number = ms.serial_number WHERE ");
		boolean haveLocation = false;
		boolean haveSerialNumber = false;
		boolean haveInspectionStatusIds = false;
		if (StringUtils.isNotBlank(serialNumber))
		{
			sqlSB.append("i.serial_number LIKE '%"+serialNumber+"%'");
			haveSerialNumber = true;
		}
		
		if (StringUtils.isNotBlank(locationCodes))
		{
			if(haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			
			haveLocation = true;
			String[] locationCodesSA = locationCodes.split(",");
			
			if (locationCodesSA.length == 1)
			{
				sqlSB.append("i.location_code = '"+locationCodes+"'");	
			}
			else
			{
				sqlSB.append("i.location_code in (");			
				
				for (int i = 0; i < locationCodesSA.length; i++)
				{
					if (i == locationCodesSA.length - 1) 
					{
						//Last element, don't append comma
						sqlSB.append("'"+locationCodesSA[i]+"')");
		            } else 
		            {
		                sqlSB.append("'"+locationCodesSA[i]+"',");
		            }
				}	
			}
		}
		
		if (StringUtils.isNotBlank(inspectionStatusIds))
		{
			if(haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			haveInspectionStatusIds = true;
			String[] inspectionStatusIdsSA = inspectionStatusIds.split(",");			
			if (inspectionStatusIdsSA.length == 1)
			{
				sqlSB.append("i.inspection_status_id = "+inspectionStatusIds+"");	
			}
			else
			{
				sqlSB.append("i.inspection_status_id in ("+inspectionStatusIds+")");	
			}
			
		}
		else
		{
			//No Inspection Status Ids were passed in, do not return Incomplete Inspections which is statusId = 5
			if(haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			haveInspectionStatusIds = true;
			sqlSB.append("i.inspection_status_id <> 5");				
		}
		
		if(haveLocation || haveSerialNumber || haveInspectionStatusIds)
		{
			sqlSB.append(" AND "); 
			sqlSB.append("ms.machine_status NOT IN ('SACHG', 'SCTRN')"); 
		}
		else
		{
			sqlSB.append("ms.machine_status NOT IN ('SACHG', 'SCTRN')"); 
		}

		sqlSB.append(" ORDER BY ");
		
		if (StringUtils.isNotBlank(sortByField))
		{
			sqlSB.append(MachineConstants.INSPECTION_PAGINATION_SORT_FIELDS.get(sortByField));
		}
		else 
		{
			sqlSB.append("ins.inspection_status_name");
		}
		
		if (StringUtils.isNotBlank(sortDirection))
		{
			sqlSB.append(" "+sortDirection+" ");
		}
		else 
		{
			sqlSB.append(" asc ");
		}
		
		sqlSB.append("OFFSET ");
		if (StringUtils.isNotBlank(pageNumber))
		{
			// Zero based OFFSET in Azure
			int pageNumberInt = (Integer.parseInt(pageNumber) - 1) * Integer.parseInt(pageSize);
			LOG.info("Azure SQL pageNumberInt = " + pageNumberInt);
			sqlSB.append(pageNumberInt+" ROWS ");
		}
		else 
		{
			sqlSB.append("0 ROWS ");
		}
		
		sqlSB.append("FETCH NEXT ");
		if (StringUtils.isNotBlank(pageSize))
		{
			sqlSB.append(pageSize+" ROWS ONLY");
		}
		else 
		{
			sqlSB.append("24 ROWS ONLY");
		}
		
		LOG.info(sqlSB.toString());
	
		List<GetInspection> inspections =  jdbcTemplate.query(sqlSB.toString(), new GetInspectionsRowMapper());
		return inspections;
	}
	
	public int getInspectionsByFiltersWithPaginationTotalRecords(String locationCodes, 
																 String inspectionStatusIds, 
																 String serialNumber)
	{

		StringBuffer sqlSB = new StringBuffer("SELECT count(i.inspection_id) FROM [inspection].[inspections] AS i INNER JOIN [inspection].[inspection_status] AS ins"
												+ " ON i.inspection_status_id = ins.inspection_status_id INNER JOIN inspection.machines AS ms ON i.serial_number = ms.serial_number WHERE ");
		boolean haveLocation = false;
		boolean haveSerialNumber = false;
		if (StringUtils.isNotBlank(serialNumber))
		{
			sqlSB.append("i.serial_number = '"+serialNumber+"'");
			haveSerialNumber = true;
		}
		
		if (StringUtils.isNotBlank(locationCodes))
		{
			if(haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
		
			haveLocation = true;
			String[] locationCodesSA = locationCodes.split(",");
			
			if (locationCodesSA.length == 1)
			{
				sqlSB.append("i.location_code = '"+locationCodes+"'");	
			}
			else
			{
				sqlSB.append("i.location_code in (");			
			
				for (int i = 0; i < locationCodesSA.length; i++)
				{
					if (i == locationCodesSA.length - 1) 
					{
						//Last element, don't append comma
						sqlSB.append("'"+locationCodesSA[i]+"')");
					} else 
					{
						sqlSB.append("'"+locationCodesSA[i]+"',");
					}
				}	
			}
		}
		
		if (StringUtils.isNotBlank(inspectionStatusIds))
		{
			if(haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			
			String[] inspectionStatusIdsSA = inspectionStatusIds.split(",");			
			if (inspectionStatusIdsSA.length == 1)
			{
				sqlSB.append("i.inspection_status_id = "+inspectionStatusIds+"");	
			}
			else
			{
				sqlSB.append("i.inspection_status_id in ("+inspectionStatusIds+")");	
			}
		
		}
		else
		{
			//No Inspection Status Ids were passed in, do not return Incomplete Inspections which is statusId = 5
			if(haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			sqlSB.append("i.inspection_status_id <> 5");				
		}
		
		LOG.info(sqlSB.toString());
		
		Integer totalRecords =  jdbcTemplate.queryForObject(sqlSB.toString(), Integer.class);
		return totalRecords;
	}

	/**
	 * V2 paginated inspection search supporting optional inspectionTypeIds (comma-separated IDs) filter
	 * and returning inspection_type.name as inspection_type.
	 */
	public List<GetInspection> getInspectionsByFiltersWithPaginationV2(String locationCodes,
																		String inspectionStatusIds,
																		String serialNumber,
																		String inspectionTypeIds,
																		String pageNumber,
																		String pageSize,
																		String sortByField,
																		String sortDirection)
	{
		StringBuffer sqlSB = new StringBuffer("SELECT i.inspection_id, ins.inspection_status_name, ms.serial_number, ms.customer_asset_number, ms.model_name, ms.make_name, ms.ship_to_number, ms.department,"
				+ " ms.machine_status, ms.customer_number, ms.customer_name, ms.configuration, i.inspection_completed_date AS approved_date,"
				+ "(SELECT TOP (1) inspector_username FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 2 ORDER BY status_modified_date DESC) AS inspector_username, "
				+ "(SELECT TOP (1) auditor_username FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 3 ORDER BY status_modified_date DESC) AS approved_auditor_username, "
				+ "(SELECT TOP (1) auditor_username FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 4 ORDER BY status_modified_date DESC) AS rejected_auditor_username, "
				+ "(SELECT TOP (1) status_modified_date FROM inspection.inspection_status_audit WHERE inspection_id = i.inspection_id AND to_inspection_status_id = 4 ORDER BY status_modified_date DESC) AS rejected_date, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 1) AS pass_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 2) AS reject_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 3) AS na_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 4) AS active_count, "
				+ "(SELECT COUNT(inspection_item_detail_id) FROM inspection.inspection_item_details WHERE inspection_id = i.inspection_id AND inspection_item_status_id = 5) AS corrected_count, "
				+ "it.name AS inspection_type "
				+ "FROM [inspection].[inspections] AS i "
				+ "INNER JOIN [inspection].[inspection_status] AS ins ON i.inspection_status_id = ins.inspection_status_id "
				+ "INNER JOIN inspection.machines AS ms ON i.serial_number = ms.serial_number "
				+ "LEFT JOIN [inspection].[inspection_plan] AS ip ON i.inspection_plan_id = ip.inspection_plan_id "
				+ "LEFT JOIN [inspection].[inspection_type] AS it ON ip.inspection_type_id = it.inspection_type_id "
				+ "WHERE ");

		boolean haveLocation = false;
		boolean haveSerialNumber = false;
		boolean haveInspectionStatusIds = false;
		boolean haveInspectionTypeIds = false;

		if (StringUtils.isNotBlank(serialNumber))
		{
			sqlSB.append("i.serial_number LIKE '%"+serialNumber+"%'");
			haveSerialNumber = true;
		}

		if (StringUtils.isNotBlank(locationCodes))
		{
			if (haveSerialNumber)
			{
				sqlSB.append(" AND ");
			}
			haveLocation = true;
			String[] locationCodesSA = locationCodes.split(",");
			if (locationCodesSA.length == 1)
			{
				sqlSB.append("i.location_code = '"+locationCodes+"'");
			}
			else
			{
				sqlSB.append("i.location_code in (");
				for (int i = 0; i < locationCodesSA.length; i++)
				{
					if (i == locationCodesSA.length - 1)
					{
						sqlSB.append("'"+locationCodesSA[i]+"')");
					}
					else
					{
						sqlSB.append("'"+locationCodesSA[i]+"',");
					}
				}
			}
		}

		if (StringUtils.isNotBlank(inspectionStatusIds))
		{
			if (haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND ");
			}
			haveInspectionStatusIds = true;
			String[] inspectionStatusIdsSA = inspectionStatusIds.split(",");
			if (inspectionStatusIdsSA.length == 1)
			{
				sqlSB.append("i.inspection_status_id = "+inspectionStatusIds+"");
			}
			else
			{
				sqlSB.append("i.inspection_status_id in ("+inspectionStatusIds+")");
			}
		}
		else
		{
			if (haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND ");
			}
			haveInspectionStatusIds = true;
			sqlSB.append("i.inspection_status_id <> 5");
		}

		if (StringUtils.isNotBlank(inspectionTypeIds))
		{
			if (haveLocation || haveSerialNumber || haveInspectionStatusIds)
			{
				sqlSB.append(" AND ");
			}
			haveInspectionTypeIds = true;
			String[] inspectionTypeIdsSA = inspectionTypeIds.split(",");
			if (inspectionTypeIdsSA.length == 1)
			{
				sqlSB.append("it.inspection_type_id = "+inspectionTypeIds.trim()+"");
			}
			else
			{
				sqlSB.append("it.inspection_type_id in ("+inspectionTypeIds.trim()+")");
			}
		}

		if (haveLocation || haveSerialNumber || haveInspectionStatusIds || haveInspectionTypeIds)
		{
			sqlSB.append(" AND ");
			sqlSB.append("ms.machine_status NOT IN ('SACHG', 'SCTRN')");
		}
		else
		{
			sqlSB.append("ms.machine_status NOT IN ('SACHG', 'SCTRN')");
		}

		sqlSB.append(" ORDER BY ");
		if (StringUtils.isNotBlank(sortByField))
		{
			sqlSB.append(MachineConstants.INSPECTION_PAGINATION_SORT_FIELDS.get(sortByField));
		}
		else
		{
			sqlSB.append("ins.inspection_status_name");
		}

		if (StringUtils.isNotBlank(sortDirection))
		{
			sqlSB.append(" " + sortDirection + " ");
		}
		else
		{
			sqlSB.append(" asc ");
		}

		sqlSB.append("OFFSET ");
		if (StringUtils.isNotBlank(pageNumber))
		{
			int pageNumberInt = (Integer.parseInt(pageNumber) - 1) * Integer.parseInt(pageSize);
			LOG.info("Azure SQL pageNumberInt = " + pageNumberInt);
			sqlSB.append(pageNumberInt + " ROWS ");
		}
		else
		{
			sqlSB.append("0 ROWS ");
		}

		sqlSB.append("FETCH NEXT ");
		if (StringUtils.isNotBlank(pageSize))
		{
			sqlSB.append(pageSize + " ROWS ONLY");
		}
		else
		{
			sqlSB.append("24 ROWS ONLY");
		}

		LOG.info(sqlSB.toString());

		return jdbcTemplate.query(sqlSB.toString(), new GetInspectionsRowMapperV2());
	}

	/**
	 * V2 total record count matching {@link #getInspectionsByFiltersWithPaginationV2}.
	 */
	public int getInspectionsByFiltersWithPaginationTotalRecordsV2(String locationCodes,
																	String inspectionStatusIds,
																	String serialNumber,
																	String inspectionTypeIds)
	{
		StringBuffer sqlSB = new StringBuffer("SELECT count(i.inspection_id) "
				+ "FROM [inspection].[inspections] AS i "
				+ "INNER JOIN [inspection].[inspection_status] AS ins ON i.inspection_status_id = ins.inspection_status_id "
				+ "INNER JOIN inspection.machines AS ms ON i.serial_number = ms.serial_number "
				+ "LEFT JOIN [inspection].[inspection_plan] AS ip ON i.inspection_plan_id = ip.inspection_plan_id "
				+ "LEFT JOIN [inspection].[inspection_type] AS it ON ip.inspection_type_id = it.inspection_type_id "
				+ "WHERE ");

		boolean haveLocation = false;
		boolean haveSerialNumber = false;
		boolean haveInspectionStatusIds = false;
		boolean haveInspectionTypeIds = false;

		if (StringUtils.isNotBlank(serialNumber))
		{
			sqlSB.append("i.serial_number LIKE '%"+serialNumber+"%'");
			haveSerialNumber = true;
		}

		if (StringUtils.isNotBlank(locationCodes))
		{
			if (haveSerialNumber)
			{
				sqlSB.append(" AND ");
			}
			haveLocation = true;
			String[] locationCodesSA = locationCodes.split(",");
			if (locationCodesSA.length == 1)
			{
				sqlSB.append("i.location_code = '"+locationCodes+"'");
			}
			else
			{
				sqlSB.append("i.location_code in (");
				for (int i = 0; i < locationCodesSA.length; i++)
				{
					if (i == locationCodesSA.length - 1)
					{
						sqlSB.append("'"+locationCodesSA[i]+"')");
					}
					else
					{
						sqlSB.append("'"+locationCodesSA[i]+"',");
					}
				}
			}
		}

		if (StringUtils.isNotBlank(inspectionStatusIds))
		{
			if (haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND ");
			}
			haveInspectionStatusIds = true;
			String[] inspectionStatusIdsSA = inspectionStatusIds.split(",");
			if (inspectionStatusIdsSA.length == 1)
			{
				sqlSB.append("i.inspection_status_id = "+inspectionStatusIds+"");
			}
			else
			{
				sqlSB.append("i.inspection_status_id in ("+inspectionStatusIds+")");
			}
		}
		else
		{
			if (haveLocation || haveSerialNumber)
			{
				sqlSB.append(" AND ");
			}
			haveInspectionStatusIds = true;
			sqlSB.append("i.inspection_status_id <> 5");
		}

		if (StringUtils.isNotBlank(inspectionTypeIds))
		{
			if (haveLocation || haveSerialNumber || haveInspectionStatusIds)
			{
				sqlSB.append(" AND ");
			}
			haveInspectionTypeIds = true;
			String[] inspectionTypeIdsSA = inspectionTypeIds.split(",");
			if (inspectionTypeIdsSA.length == 1)
			{
				sqlSB.append("it.inspection_type_id = "+inspectionTypeIds.trim()+"");
			}
			else
			{
				sqlSB.append("it.inspection_type_id in ("+inspectionTypeIds.trim()+")");
			}
		}

		if (haveLocation || haveSerialNumber || haveInspectionStatusIds || haveInspectionTypeIds)
		{
			sqlSB.append(" AND ");
			sqlSB.append("ms.machine_status NOT IN ('SACHG', 'SCTRN')");
		}
		else
		{
			sqlSB.append("ms.machine_status NOT IN ('SACHG', 'SCTRN')");
		}

		LOG.info(sqlSB.toString());

		return jdbcTemplate.queryForObject(sqlSB.toString(), Integer.class);
	}
	
	public void getItemDetailCommentsByItemDetailIds(List<MachineInspectionItemDetail> machineInspectionItemDetails)
	{
		LOG.info("Calling getItemDetailCommentsByItemDetailIds");
		Map<Long, MachineInspectionItemDetail> itemDetailMap = new HashMap<Long, MachineInspectionItemDetail>();
		StringBuffer sbItemDetailIds = new StringBuffer();
		for (int i = 0; i < machineInspectionItemDetails.size(); i++) 
		{	
			itemDetailMap.put(machineInspectionItemDetails.get(i).getInspectionItemDetailId(), machineInspectionItemDetails.get(i));
			if (i == machineInspectionItemDetails.size() - 1) {
				sbItemDetailIds.append(machineInspectionItemDetails.get(i).getInspectionItemDetailId());
            } else {
                sbItemDetailIds.append(machineInspectionItemDetails.get(i).getInspectionItemDetailId());
                sbItemDetailIds.append(",");
            }
		}
		
		StringBuffer sqlSB = new StringBuffer("SELECT inspection_item_detail_comment_id, inspection_item_detail_id, username, comment, comment_date"
				+ " FROM [inspection].[inspection_item_detail_comments]"
				+ " WHERE inspection_item_detail_id IN ("+sbItemDetailIds.toString()+")");
		sqlSB.append(" ORDER By inspection_item_detail_id ASC, comment_date DESC");		
		LOG.debug(sqlSB.toString());
	
		List<InspectionItemDetailComment> itemDetailComments =  jdbcTemplate.query(sqlSB.toString(), new GetItemDetailCommentRowMapper());
		for (InspectionItemDetailComment itemDetailComment : itemDetailComments)
		{
			itemDetailMap.get(itemDetailComment.getInspection_item_detail_id()).getComments().add(itemDetailComment);
		}
		LOG.info("End getItemDetailCommentsByItemDetailIds");
	}
	
	public DefectTree exec_sp_InsertDefectTree(int version, String treeJson) {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_InsertDefectTree");
		SqlParameterSource in = new MapSqlParameterSource()
				.addValue("p_tree_version", version)
				.addValue("p_tree_json", treeJson);
		jdbcCall.returningResultSet("rs_insertDefectTree", (rs, rowNum) -> {
			DefectTree defectTree = new DefectTree();
			defectTree.setTree_id(rs.getLong("tree_id"));
		    return defectTree;
		});
		Map<String, Object> out = jdbcCall.execute(in);
		
		@SuppressWarnings("unchecked")
		List<DefectTree> defectTreeList = (List<DefectTree>) out.get("rs_insertDefectTree");
		return defectTreeList.get(0);
	}
	
	public List<InspectionPlanItemByPlanId> exec_sp_GetInspectionPlanItemsByPlanId(Long inspectionPlanId) {
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withSchemaName("inspection").withProcedureName("sp_GetInspectionPlanItemsByPlanId");
		SqlParameterSource in = new MapSqlParameterSource()
				.addValue("p_inspection_plan_id", inspectionPlanId);
		jdbcCall.returningResultSet("rs_getInspectionPlanItemsByPlanId", (rs, rowNum) -> {
			InspectionPlanItemByPlanId inspectionPlanItemByPlanId = new InspectionPlanItemByPlanId();
			inspectionPlanItemByPlanId.setInspectionPlanItemId(rs.getLong("inspection_plan_item_id"));
			inspectionPlanItemByPlanId.setDescription(rs.getString("description"));
			inspectionPlanItemByPlanId.setSequence(rs.getInt("sequence"));	
			inspectionPlanItemByPlanId.setInspectionItemId(rs.getLong("inspection_item_id"));			
		    return inspectionPlanItemByPlanId;
		});
		Map<String, Object> out = jdbcCall.execute(in);	
		
		@SuppressWarnings("unchecked")
		List<InspectionPlanItemByPlanId> inspectionPlanItems = (List<InspectionPlanItemByPlanId>) out.get("rs_getInspectionPlanItemsByPlanId");
		return inspectionPlanItems;
	}
	
	public List<PartsManual> getPartsSerialSearch(String searchedSerialNumber, String searchedModel, String searchedManual, String searchedBrand)
	{
		StringBuffer sqlSB = new StringBuffer("SELECT serial_number,model,manual,brand_code FROM manuals.parts_manual_serial_number_look_up WHERE ");
		boolean haveSerialNumber = false;
		boolean haveModel = false;
		boolean haveManual = false;
		
		if (StringUtils.isNotBlank(searchedSerialNumber))
		{	
			sqlSB.append("serial_number LIKE '"+searchedSerialNumber+"%'");
			haveSerialNumber = true;
		}
		
		if (StringUtils.isNotBlank(searchedModel))
		{
			if(haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			
			haveModel = true;
			sqlSB.append("model LIKE '"+searchedModel+"%'");	
		}
		
		if (StringUtils.isNotBlank(searchedManual))
		{
			if(haveModel || haveSerialNumber)
			{
				sqlSB.append(" AND "); 
			}
			haveManual = true;
			sqlSB.append("manual LIKE '"+searchedManual+"%'");
		}
		
		if (StringUtils.isNotBlank(searchedBrand))
		{
			if(haveModel || haveSerialNumber || haveManual)
			{
				sqlSB.append(" AND "); 
			}			
			sqlSB.append("brand_code = '"+searchedBrand.toUpperCase()+"'");
		}
		
		sqlSB.append(" ORDER By serial_number desc");
		
		LOG.info(sqlSB.toString());
	
		List<PartsManual> partsManuals =  jdbcTemplate.query(sqlSB.toString(), new GetPartsSerialRowMapper());
		return partsManuals;
	}
	
}
