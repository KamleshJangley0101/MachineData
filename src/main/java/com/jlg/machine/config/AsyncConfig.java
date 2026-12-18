package com.jlg.machine.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.jlg.machine.filter.MachineMdcTaskDecorator;

@EnableAsync
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    @Bean(name = "partsManualExecutor")
    Executor taskExecutorPartsManual() {
    	ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MachineMdcTaskDecorator());
        executor.setThreadNamePrefix("partsManualExecutor-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "completeInspectionExecutor")
    Executor taskExecutorCompleteInspection() {
    	ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MachineMdcTaskDecorator());
        executor.setThreadNamePrefix("completeInspectionExecutor-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "loadMachinesForInspectionExecutor")
    Executor taskExecutorLoadMachinesForInspection() {
    	ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MachineMdcTaskDecorator());
        executor.setThreadNamePrefix("loadMachinesForInspectionExecutor-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "updateAConfigMachinesExecutor")
    Executor taskExecutorUpdateAConfigForAllMachines() {
    	ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MachineMdcTaskDecorator());
        executor.setThreadNamePrefix("updateAConfigMachinesExecutor-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "cleanUpOlderInspectionsExecutor")
    Executor taskExecutorCleanUpOlderInspections() {
    	ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MachineMdcTaskDecorator());
        executor.setThreadNamePrefix("cleanUpOlderInspectionsExecutor-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "submitInspectionExecutor")
    Executor taskExecutorsubmitInspectionExecutor() {
    	ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MachineMdcTaskDecorator());
        executor.setThreadNamePrefix("submitInspectionExecutor-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "syncMachineDetailsWithXAExecutor")
    Executor taskExecutorSyncMachineDetailsWithXA() {
    	ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new MachineMdcTaskDecorator());
        executor.setThreadNamePrefix("syncMachineDetailsWithXAExecutor-");
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "completeStreamInspectionExecutor")
    ThreadPoolTaskExecutor appTaskExecutor() {
      var exec = new ThreadPoolTaskExecutor();
      exec.setCorePoolSize(16);
      exec.setMaxPoolSize(64);
      exec.setQueueCapacity(1000);
      exec.setThreadNamePrefix("complete-stream-async-");
      exec.initialize();
      return exec;
    }
}
