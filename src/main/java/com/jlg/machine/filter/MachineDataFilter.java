package com.jlg.machine.filter;

import java.io.IOException;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;

@Component
public class MachineDataFilter implements Filter{
	
	//private static final Logger LOG = LoggerFactory.getLogger(MachineDataFilter.class);
	private static final String TRACE_ID = "jlg-trace-id";

	@Override
	public void doFilter(jakarta.servlet.ServletRequest request, jakarta.servlet.ServletResponse response,
			jakarta.servlet.FilterChain chain) throws IOException, jakarta.servlet.ServletException {
		try{
			//String oleSessionId = "";// ((HttpServletRequest) request).getHeader(SESSION_ID);
			String oleTraceId = ""; //((HttpServletRequest) request).getHeader(TRACE_ID);
		    UUID gtwRequestId = UUID.randomUUID();
		    //LOG.info("Data from request headers -> OleTraceId : " + oleTraceId + " sessionId : " +  oleSessionId);
		    //if(StringUtils.isEmpty(oleTraceId)) {
		    //	LOG.info("jlg-trace-id not found in header. Creating new one "+ gtwRequestId);
		    //}
	        //MDC.put("ole-session-id", oleSessionId);	      
	        
	        MDC.put(TRACE_ID, StringUtils.isEmpty(oleTraceId) ? gtwRequestId.toString() : oleTraceId);
	        
	        /*
	        ContentCachingRequestWrapper cachedRequest = null;
	        if (request instanceof HttpServletRequest) {
				// wrapper allows retrieval of request body in an ExceptionHandler
	        	cachedRequest = new ContentCachingRequestWrapper((jakarta.servlet.http.HttpServletRequest) request);
				//request = (ServletRequest) new ContentCachingRequestWrapper((HttpServletRequest) request);
			}
			*/
			chain.doFilter(request, response);
			
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally{
			// Tear down MDC data. Cleans up the ThreadLocal data
	        MDC.clear();
		}
		
	}
		
	}

