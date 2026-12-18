package com.jlg.machine.util;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.net.ssl.SSLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.inspection.defect.Components;
import com.jlg.inspection.defect.DefectType;
import com.jlg.inspection.defect.JamesFullDefectTree;
import com.jlg.inspection.defect.ProductType;
import com.jlg.inspection.defect.ProductTypes;
import com.jlg.inspection.defect.SubComponents;
import com.jlg.inspection.dto.DefectProductType;
import com.jlg.inspection.repository.DefectProductTypeRepository;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

@Component
public class CreateDefectTreeFullUtil {
	
	private static final Logger LOG = LoggerFactory.getLogger(CreateDefectTreeFullUtil.class);
	private static WebClient webClient;
	
	@Autowired DefectProductTypeRepository defectProductTypeRepo;
	
	@Value("${james.defect.tree.url}")
    private String jamesDefectTreeUrl;
	/*
	public String createFullDefectTreeJSON() throws JsonProcessingException  {
		LOG.info("Starting createFullDefectTreeJSON");
		String jamesJson = "";
		
		try
    	{
			jamesJson = webClient.get()                    
                    .retrieve()             
                    .bodyToMono(String.class)
                    .block();
    	} catch(Exception ex)
    	{
    		LOG.error("Error getting JaMES Defect Tree with URL");
    	}    
		
		JsonNode rootNode = mapper.readTree(jamesJson);
		
		JamesDefectTree defectTree = new JamesDefectTree();		
    	Map<Integer, ProductType> productTypeMap = new HashMap<Integer, ProductType>();
    	Iterable<DefectProductType> defectProductTypes = defectProductTypeRepo.findAll();
    	for (DefectProductType productType : defectProductTypes)
    	{
    		productTypeMap.put(productType.getProduct_type_id().intValue(), new ProductType(productType.getProduct_type_name(), productType.getProduct_type_id().intValue()));    		
    	}
    	/*
    	//These will need added to the database so as new get added, it doesn't require a deploy
    	productTypeMap.put(17, new ProductType("Boom Lift", 17));
    	productTypeMap.put(19, new ProductType("Telehandler", 19));
    	productTypeMap.put(9, new ProductType("TMH", 9));
    	productTypeMap.put(18, new ProductType("TMB", 18));
    	//Values equal or greater than 10000 are placeholders until Quality get defect branches created
    	productTypeMap.put(10000, new ProductType("Scissor Lifts", 10000));
    	productTypeMap.put(10001, new ProductType("Toucan", 10001));
    	productTypeMap.put(10002, new ProductType("Vertical Lifts", 10002));
    	productTypeMap.put(10003, new ProductType("Stock Pickers", 10003));
    	productTypeMap.put(10004, new ProductType("Scissor Lifts", 10004));
    	productTypeMap.put(10005, new ProductType("Compact Crawler Boom Lifts", 10005));
    	productTypeMap.put(10006, new ProductType("Ecolifts-Pecolifts", 10006));
    	productTypeMap.put(10007, new ProductType("LiftPods", 10007));
    	**		
		if (rootNode.isArray()) {	
            for (JsonNode node : rootNode) {            	
                String productTypeName = node.path("Location").asText();
                int productTypeId = node.path("LocationID").asInt();
                String componentName = node.path("Zone").asText();
                int componentId = node.path("ZoneID").asInt();
                String subComponentName = node.path("Category").asText();
                int subComponentId = node.path("CategoryID").asInt();
                String defectTypeName = node.path("DefectType").asText();
                int defectTypeId = node.path("DefectTypeID").asInt();
                boolean status = node.path("Status").asBoolean();
                try {
                	if(status)
                	{
		                ProductType productType = productTypeMap.get(productTypeId);     
		                com.jlg.inspection.defect.Component component = (productType.getComponentsMap().get(componentId) == null) ? new com.jlg.inspection.defect.Component(componentName, componentId) : productType.getComponentsMap().get(componentId);
		                SubComponent subComponent = (component.getSubComponentsMap().get(subComponentId) == null) ? new SubComponent(subComponentName, subComponentId) : component.getSubComponentsMap().get(subComponentId);
		                DefectType defectType = (subComponent.getDefectTypesMap().get(defectTypeId) == null) ? new DefectType(defectTypeName, defectTypeId) : subComponent.getDefectTypesMap().get(defectTypeId);
		                // Update Objects
		                subComponent.updateDefectTypesMap(defectType.getDefectTypeId(), defectType);
		                component.updateSubComponentsMap(subComponent.getSubComponentId(), subComponent);
		                productType.updateComponentsMap(component.getComponentId(), component);
		                defectTree.updateProductTypeMap(productType.getProductTypeId(), productType);
                	}
                } catch (NullPointerException npe)
                {
                	LOG.error("Null found in ProductType: " + productTypeName +". Failed on Component: "+ componentName + ", Sub-Component: "+subComponentName+", DefectTypeId: "+defectTypeId+", DefectType: "+ defectTypeName);                	
                }                             
            }
        }
		
		for (Map.Entry<Integer, ProductType> entry : productTypeMap.entrySet()) {
			Integer productTypeId = entry.getKey();
			ProductType productType = entry.getValue();
			if (productTypeId >= 10000) 
			{				
				com.jlg.inspection.defect.Component component = new com.jlg.inspection.defect.Component("Other", 162);
				SubComponent subComponent = new SubComponent("Other", 396);
				Map<Integer, DefectType> defectTypesMap = new HashMap<Integer, DefectType>();
				defectTypesMap.put(10000, new DefectType("Corrosion", 10000));
				defectTypesMap.put(10001, new DefectType("Damaged", 10001));
				defectTypesMap.put(10002, new DefectType("Defective", 10002));
				defectTypesMap.put(10003, new DefectType("Does Not Fit", 10003));
				defectTypesMap.put(10004, new DefectType("Incorrect/Wrong", 10004));
				defectTypesMap.put(10005, new DefectType("Leaking", 10005));
				defectTypesMap.put(10006, new DefectType("Loose", 10006));
				defectTypesMap.put(10007, new DefectType("Low", 10007));
				defectTypesMap.put(10008, new DefectType("Missing/Incomplete", 10008));				
				subComponent.setDefectTypesMap(defectTypesMap);
				Map<Integer, SubComponent> subComponentsMap = new HashMap<Integer, SubComponent>();
				subComponentsMap.put(396, subComponent);
				component.setSubComponentsMap(subComponentsMap);
				Map<Integer, com.jlg.inspection.defect.Component> componentsMap = new HashMap<Integer, com.jlg.inspection.defect.Component>();
				componentsMap.put(162, component);
				productType.setComponentsMap(componentsMap);
				defectTree.updateProductTypeMap(productTypeId, productType);
			}		    
		}
		
		//defectTree.getProductTypeMap().get(10004).getComponentsMap().get(162).getSubComponentsMap().get(396).getDefectTypesMap().get(10002).getDefectType();
		
		mapper = new ObjectMapper();
        return mapper.writeValueAsString(defectTree);           
    }
	*/
	public String createFullDefectTreeJSON() throws JsonProcessingException  {
		LOG.info("Starting createFullDefectTreeJSON");
		
		String jamesJson = "";
		ObjectMapper objectMapper = new ObjectMapper();
		
		try
    	{
			jamesJson = webClient.get()                    
                    .retrieve()             
                    .bodyToMono(String.class)
                    .block();
    	} catch(Exception ex)
    	{
    		LOG.error("Error getting JaMES Defect Tree with URL");
    	}    
		JsonNode rootNode = objectMapper.readTree(jamesJson);
		
		JamesFullDefectTree defectTree = new JamesFullDefectTree();
		Map<Integer, ProductType> productTypeMap = new HashMap<Integer, ProductType>();
		List<ProductTypes> productTypes = new ArrayList<ProductTypes>();
		Map<Integer, List<Components>> components = new HashMap<>();
		Map<Integer, List<SubComponents>> subComponents = new HashMap<>();
		Map<Integer, List<DefectType>> defects = new HashMap<>();
		
    	
    	Iterable<DefectProductType> defectProductTypes = defectProductTypeRepo.findAll();
    	for (DefectProductType productType : defectProductTypes)
    	{   
    		productTypeMap.put(productType.getProduct_type_id().intValue(), new ProductType(productType.getProduct_type_name(), productType.getProduct_type_id().intValue()));
    		productTypes.add(new ProductTypes(productType.getProduct_type_name(), productType.getProduct_type_id().intValue()));
    	}
    	
    	LOG.info("About to enter array");
		if (rootNode.isArray()) {	
            for (JsonNode node : rootNode) {            	
                String productTypeName = node.path("Location").asText();
                int productTypeId = node.path("LocationID").asInt();
                String componentName = node.path("Zone").asText();
                int componentId = node.path("ZoneID").asInt();
                String subComponentName = node.path("Category").asText();
                int subComponentId = node.path("CategoryID").asInt();
                String defectTypeName = node.path("DefectType").asText();
                int defectTypeId = node.path("DefectTypeID").asInt();
                boolean status = node.path("Status").asBoolean();
                try {
                	if(status)
                	{		              
		                //com.jlg.inspection.defect.Component component = (productType.getComponentsMap().get(componentId) == null) ? new com.jlg.inspection.defect.Component(componentName, componentId) : productType.getComponentsMap().get(componentId);
		                Components component = new Components(componentName, componentId);
		                SubComponents subComponent = new SubComponents(subComponentName, subComponentId);
		                DefectType defectType = new DefectType(defectTypeName, defectTypeId);
		                //Components		               
		                if (components.containsKey(productTypeId)) {
		                	boolean foundComponent = false;
		                	for (Components componentTemp : components.get(productTypeId)) 
		                	{
		                		if(componentTemp.getComponentId() == componentId) {
		                			foundComponent = true;
		                			break;
		                		}
		                	}
		                	if(!foundComponent) 
		                	{
		                		components.get(productTypeId).add(component);
		                	}
		                	
		                } else {
		                	List<Components> componentList = new ArrayList<>();
		                	componentList.add(component);
		                	components.put(productTypeId, componentList);
		                }
		                //SubComponents
		                if (subComponents.containsKey(componentId)) {
		                	boolean foundSubComponent = false;
		                	for (SubComponents componentTemp : subComponents.get(componentId)) 
		                	{
		                		if(componentTemp.getSubComponentId() == subComponentId) {
		                			foundSubComponent = true;
		                			break;
		                		}
		                	}
		                	if(!foundSubComponent) 
		                	{
		                		subComponents.get(componentId).add(subComponent);
		                	}
		                } else {
		                	List<SubComponents> subComponentList = new ArrayList<>();
		                	subComponentList.add(subComponent);
		                	subComponents.put(componentId, subComponentList);
		                }
		                //Defects
		                if (defects.containsKey(subComponentId)) {
		                	boolean foundDefectType = false;
		                	for (DefectType defectTypeTemp : defects.get(subComponentId)) 
		                	{
		                		if(defectTypeTemp.getDefectTypeId() == defectTypeId) {
		                			foundDefectType = true;
		                			break;
		                		}
		                	}
		                	if(!foundDefectType) 
		                	{
		                		defects.get(subComponentId).add(defectType);
		                	}
		                } else {
		                	List<DefectType> defectTypeList = new ArrayList<>();
		                	defectTypeList.add(defectType);
		                	defects.put(subComponentId, defectTypeList);
		                }
                	}
                } catch (NullPointerException npe)
                {
                	LOG.error("Null found in ProductType: " + productTypeName +". Failed on Component: "+ componentName + ", Sub-Component: "+subComponentName+", DefectTypeId: "+defectTypeId+", DefectType: "+ defectTypeName);                	
                }                             
            }
        }
		
		for (Map.Entry<Integer, ProductType> entry : productTypeMap.entrySet()) {
			Integer productTypeId = entry.getKey();			
			if (productTypeId >= 10000) 
			{				
				Components component = new Components("Other", 162);
				SubComponents subComponent = new SubComponents("Other", 396);
				Map<Integer, DefectType> defectTypesMap = new HashMap<Integer, DefectType>();
				defectTypesMap.put(10000, new DefectType("Corrosion", 10000));
				defectTypesMap.put(10001, new DefectType("Damaged", 10001));
				defectTypesMap.put(10002, new DefectType("Defective", 10002));
				defectTypesMap.put(10003, new DefectType("Does Not Fit", 10003));
				defectTypesMap.put(10004, new DefectType("Incorrect/Wrong", 10004));
				defectTypesMap.put(10005, new DefectType("Leaking", 10005));
				defectTypesMap.put(10006, new DefectType("Loose", 10006));
				defectTypesMap.put(10007, new DefectType("Low", 10007));
				defectTypesMap.put(10008, new DefectType("Missing/Incomplete", 10008));				
				
				//Components		                         
            	List<Components> componentList = new ArrayList<>();
            	componentList.add(component);
            	components.put(productTypeId, componentList);
          
                //SubComponents                
            	List<SubComponents> subComponentList = new ArrayList<>();
            	subComponentList.add(subComponent);
            	subComponents.put(component.getComponentId(), subComponentList);
                
                //Defects               
            	List<DefectType> defectTypeList = new ArrayList<>();
            	defectTypeList.add(new DefectType("Corrosion", 10000));
            	defectTypeList.add(new DefectType("Damaged", 10001));
            	defectTypeList.add(new DefectType("Defective", 10002));
            	defectTypeList.add(new DefectType("Does Not Fit", 10003));
            	defectTypeList.add(new DefectType("Incorrect/Wrong", 10004));
            	defectTypeList.add(new DefectType("Leaking", 10005));
            	defectTypeList.add(new DefectType("Loose", 10006));
            	defectTypeList.add(new DefectType("Low", 10007));
            	defectTypeList.add(new DefectType("Missing/Incomplete", 10008));         		
            	defects.put(subComponent.getSubComponentId(), defectTypeList);
			}		    
		}
		
		//defectTree.getProductTypeMap().get(10004).getComponentsMap().get(162).getSubComponentsMap().get(396).getDefectTypesMap().get(10002).getDefectType();
		defectTree.setProductTypes(productTypes);
		for (Map.Entry<Integer, List<Components>> entry : components.entrySet()) {
			Integer productTypeId = entry.getKey();	
			List<Components> componentsTemp = entry.getValue();
			List<Components> componentsWithoutDuplicates = new ArrayList<>(new HashSet<>(componentsTemp));
			components.put(productTypeId, componentsWithoutDuplicates);
		}
		defectTree.setComponents(components);
		for (Map.Entry<Integer, List<SubComponents>> entry : subComponents.entrySet()) {
			Integer componentId = entry.getKey();	
			List<SubComponents> subComponentsTemp = entry.getValue();
			List<SubComponents> subComponentsWithoutDuplicates = new ArrayList<>(new HashSet<>(subComponentsTemp));
			subComponents.put(componentId, subComponentsWithoutDuplicates);
		}
		defectTree.setSubComponents(subComponents);
		for (Map.Entry<Integer, List<DefectType>> entry : defects.entrySet()) {
			Integer subComponentId = entry.getKey();	
			List<DefectType> defectTypesTemp = entry.getValue();
			List<DefectType> defectTypesWithoutDuplicates = new ArrayList<>(new HashSet<>(defectTypesTemp));
			defects.put(subComponentId, defectTypesWithoutDuplicates);
		}
		defectTree.setDefects(defects);
		
        return objectMapper.writeValueAsString(defectTree);        
    }
	
	@PostConstruct
	private void getWebClientForDefectTree() throws SSLException
	{
		LOG.info("Creating WebClient for Defect Tree");			
		SslContext context = SslContextBuilder.forClient()
			    .trustManager(InsecureTrustManagerFactory.INSTANCE)
			    .build();

		ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
														.evictInBackground(Duration.ofSeconds(300)).build();

		HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));
		    		
		webClient = WebClient.builder()
	        .baseUrl(jamesDefectTreeUrl)	        
	        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
	        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
	        .clientConnector(new ReactorClientHttpConnector(httpClient))
	        .codecs(codecs -> codecs
	                .defaultCodecs()
	                .maxInMemorySize(1000 * 1024))
	        .build();
	} 

}
