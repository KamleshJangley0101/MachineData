package com.jlg.machine.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DateUtil {

	private static final Logger LOG = LoggerFactory.getLogger(DateUtil.class);
	
	private static final String dateFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
	
	public Date getDateFromString(String stringDate){
		Date parsedDate = null;
		try {
        	 SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
        	 sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        	 parsedDate = sdf.parse(stringDate);    
        } catch (ParseException e) {
        	LOG.error("Error parsing date field. Error -->" , e.getMessage());
        }
		return parsedDate;
	}
	
	public int getCYYMMDD(Date date){
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		
		int val = ((cal.get(Calendar.YEAR) - 1900) * 10000) +
	                  ((cal.get(Calendar.MONTH) + 1) * 100) +
	                  cal.get(Calendar.DAY_OF_MONTH);
	    return val;
	}
	
	public int getCYYMMDDFromStringDate(String stringDate){
		int cyymmddVal = 0;
		try{
			Calendar cal = Calendar.getInstance();
			cal.setTime(getDateFromString(stringDate));
			
			cyymmddVal = ((cal.get(Calendar.YEAR) - 1900) * 10000) +
		                  ((cal.get(Calendar.MONTH) + 1) * 100) +
	                  cal.get(Calendar.DAY_OF_MONTH);
		}
		catch(Exception e){
			LOG.error("Error parsing CYYMMDD date field from String. Error -->" , e.getMessage());
		}
		LOG.info("Parsed string date : {} to CYYMMDD format. Value --> {}", stringDate, cyymmddVal);
	    return cyymmddVal;
	}
	
	public int getTimeFromStringDate(String stringDate){
		int time = 0;
		try{
			Calendar cal = Calendar.getInstance();
			cal.setTime(getDateFromString(stringDate));
			time = cal.get(Calendar.HOUR_OF_DAY) * 10000 + cal.get(Calendar.MINUTE) * 100 + cal.get(Calendar.SECOND);
		}
		catch(Exception e){
			LOG.error("Error parsing CYYMMDD date field from String. Error -->" , e.getMessage());
		}
		
		LOG.info("Parsed time from string date : {}. Value --> {}", stringDate, time);
	    return time;
	}
	
	public boolean isParsableDate(String format, String stringDate){
		try {
			 SimpleDateFormat sdf = new SimpleDateFormat(format);
        	 sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        	 sdf.parse(stringDate);
        } catch (Exception e) {
        	return Boolean.FALSE;
        }
		return Boolean.TRUE;
	}
}
