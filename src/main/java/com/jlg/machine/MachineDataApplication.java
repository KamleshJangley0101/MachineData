package com.jlg.machine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import io.github.mweirauch.micrometer.jvm.extras.ProcessMemoryMetrics;
import io.github.mweirauch.micrometer.jvm.extras.ProcessThreadMetrics;
import io.micrometer.core.instrument.binder.MeterBinder;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@EnableAutoConfiguration
@ComponentScan(basePackages = "com.jlg.machine")
@EnableJpaRepositories(basePackages="com.jlg.inspection.repository")
@EntityScan("com.jlg.inspection.dto")
@OpenAPIDefinition(
		info= @Info(title="Machine Service", version="v1", 
					description="This service is for accessing machine related data."
		))
public class MachineDataApplication {

	public static void main(String args[]){
		SpringApplication springApplication = new SpringApplication(MachineDataApplication.class);
		springApplication.run(args);
	}

    // Instruct Micrometer to process additional metrics
    @Bean
    public MeterBinder processMemoryMetrics() {
        return new ProcessMemoryMetrics();
    }

    @Bean
    public MeterBinder processThreadMetrics() {
        return new ProcessThreadMetrics();
    }
}
