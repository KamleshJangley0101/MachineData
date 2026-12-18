package com.jlg.inspection.dto;

import org.springframework.stereotype.Component;


@Component
public class DefectTreeCache {

	/*
	private static Map<Long, SecurityCacheDTO> store = new HashMap<Long, SecurityCacheDTO>();
	static {
		store.put(1L, new SecurityCacheDTO(1, ""));
	}

	@CachePut(value="securityCache", key="#id")
	public SecurityCacheDTO putSecurityCache(long id, String newAccessKey)
	{
		SecurityCacheDTO cache = store.get(id);
		cache.setAccessKey(newAccessKey);
		return cache;
	}
	
	@Cacheable(value="securityCache", key="#id")
	public SecurityCacheDTO getSecurityCache(long id) 
	{	
		SecurityCacheDTO cache = store.get(id);
		return cache;
	}

	@CacheEvict(value="securityCache", key="#id")
    public void evictSecurityCache(long id){
    }
    */		
}
