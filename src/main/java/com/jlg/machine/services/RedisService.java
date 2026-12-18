package com.jlg.machine.services;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.time.StopWatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.jlg.inspection.dto.JLGModel;
import com.jlg.inspection.repository.ModelLookUpRepository;
import com.jlg.machine.MachineConstants;

/**
 * @author jhines This service interacts with the Azure Redis Cache 
 *
 */
@Service
public class RedisService {
	
	private static Logger LOG = LoggerFactory.getLogger(RedisService.class);
	
	@Autowired
    @Qualifier("redisTemplateJLGModels")
    private RedisTemplate<String, Map<String, String>> redisTemplateJLGModels;	
	
	@Value("${redis.enabled}")
    private boolean useRedis;
	
	@Autowired ModelLookUpRepository modelRepository;
	
	public String searchJlgModelLookupFromRedis(String model) {
		LOG.info("START - Calling searchJlgModelLookupFromRedis method.");
		StopWatch watch = new StopWatch();
	    watch.start();
	    
	    Map<String, String> jlgModelMap = new HashMap<String, String>();
	    String publicationModel = "";
	    
		if (useRedis)
		{
			jlgModelMap = redisTemplateJLGModels.opsForValue().get(MachineConstants.JLG_MODELS_REDIS);
			if (jlgModelMap == null || jlgModelMap.isEmpty())
			{
				// Load Redis Cache with JLG Models from the AccessDB
				try 
				{
					Iterable<JLGModel> jlgModels = modelRepository.findAll();
					jlgModelMap = buildJLGModelMap(jlgModels);
					redisTemplateJLGModels.opsForValue().set(MachineConstants.JLG_MODELS_REDIS, jlgModelMap, 14, TimeUnit.DAYS);										
				    LOG.info("RED0001 - Redis was search and no JLG Models map was found, set and will be cached for 2 weeks");
				}
				catch (Exception ex)
				{
					ex.printStackTrace();
					LOG.error("Error attempting put to redisTemplate" + ex.getMessage());
				}
				
				publicationModel = setPublicationModel(jlgModelMap, model);
			}
			else 
			{
				publicationModel = setPublicationModel(jlgModelMap, model);
			}							
		}
		else
		{
			jlgModelMap = buildJLGModelMap(modelRepository.findAll());
			publicationModel = setPublicationModel(jlgModelMap, model);
		}
		
		 watch.stop();
		 LOG.info(String.format("searchJlgModelLookupFromRedis call lapse time (ms): %s", watch.getTime()));
		 return publicationModel;
	}
	
	public Map<String, String> getJlgModelsFromRedis() {
		LOG.info("START - Calling getJlgModelsFromRedis method.");
		StopWatch watch = new StopWatch();
	    watch.start();
	    
	    Map<String, String> jlgModelMap = new HashMap<String, String>();
	    
		if (useRedis)
		{
			jlgModelMap = redisTemplateJLGModels.opsForValue().get(MachineConstants.JLG_MODELS_REDIS);
			if (jlgModelMap == null || jlgModelMap.isEmpty())
			{
				// Load Redis Cache with JLG Models from the AccessDB
				try 
				{
					Iterable<JLGModel> jlgModels = modelRepository.findAll();
					jlgModelMap = buildJLGModelMap(jlgModels);
					redisTemplateJLGModels.opsForValue().set(MachineConstants.JLG_MODELS_REDIS, jlgModelMap, 14, TimeUnit.DAYS);										
				    LOG.info("RED0001 - Redis was search and no JLG Models map was found, set and will be cached for 2 weeks");
				}
				catch (Exception ex)
				{
					ex.printStackTrace();
					LOG.error("Error attempting put to redisTemplate" + ex.getMessage());
				}
			}						
		}
		else
		{
			jlgModelMap = buildJLGModelMap(modelRepository.findAll());
		}
		
		 watch.stop();
		 LOG.info(String.format("jlgModelLookupFromRedis call lapse time (ms): %s", watch.getTime()));
		 return jlgModelMap;
	}
	
	
	
	private Map<String, String> buildJLGModelMap(Iterable<JLGModel> jlgModels)
	{
		Map<String, String> jlgModelMap = new HashMap<String, String>();
		for (JLGModel jlgModel : jlgModels)
		{
			jlgModelMap.put(jlgModel.getXa_model(), jlgModel.getPublication_model());
		}
		return jlgModelMap;
	}
	
	private synchronized String setPublicationModel(Map<String, String> jlgModelMap, String model)
	{
		if(jlgModelMap.get(model) == null) 
		{
			return model;
		}
		else
		{
			return jlgModelMap.get(model);
		}
	}
	   			
}
