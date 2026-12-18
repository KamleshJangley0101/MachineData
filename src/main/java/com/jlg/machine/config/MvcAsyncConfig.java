package com.jlg.machine.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcAsyncConfig implements WebMvcConfigurer {

private final AsyncTaskExecutor completeStreamInspectionExecutor;

	public MvcAsyncConfig(@Qualifier("completeStreamInspectionExecutor") AsyncTaskExecutor completeStreamInspectionExecutor) {
	 this.completeStreamInspectionExecutor = completeStreamInspectionExecutor;
	}
	
	@Override
	public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
	 configurer.setTaskExecutor(completeStreamInspectionExecutor);  
	 configurer.setDefaultTimeout(30_000L);
	}
}
