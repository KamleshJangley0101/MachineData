package com.jlg.machine.security;

/**
 * 
 */

import java.util.StringTokenizer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import com.jlg.machine.MachineConstants;




/**
 * @author jhines
 *
 */

@EnableWebSecurity
@EnableMethodSecurity
@Configuration
public class SecurityConfiguration
{
	private static final Logger LOG = LoggerFactory.getLogger(SecurityConfiguration.class);
	
	@Value("${auth.basic.gateway}")
	private String authGateway;

  @Value("${auth.basic.shippensburg}")
  private String authShippensburg;

	@Value("${auth.basic.ole}")
	private String authOle;
	
	@Value("${auth.basic.clear.mobile}")
	private String authClearSkyMobile;
	
	@Value("${auth.basic.pcs}")
	private String authPcs;
	
	@Value("${auth.basic.mfg}")
	private String authMfg;
	
	@Value("${auth.basic.clear.apim}")
	private String authClearApim;
	
	@Value("${auth.basic.ion}")
	private String authIon;

	@Value("${auth.basic.ausa}")
	private String authAusa;

    @Bean
    AuthenticationManager authenticationManager(HttpSecurity httpSecurity, UserDetailsService userDetailsService, BCryptPasswordEncoder bCryptPasswordEncoder) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = httpSecurity.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.userDetailsService(userDetailsService)
          .passwordEncoder(bCryptPasswordEncoder);
        return authenticationManagerBuilder.build();
    }

    @Bean
    UserDetailsService userDetailsService(BCryptPasswordEncoder bCryptPasswordEncoder) {
    	InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager();
    	
	 	StringTokenizer gatewayTokenizer = new StringTokenizer(authGateway, ":");
		String gatewayUname = gatewayTokenizer.nextToken();
		String gatewayPassword = gatewayTokenizer.nextToken();
		manager.createUser(User.withUsername(gatewayUname).password(bCryptPasswordEncoder.encode(gatewayPassword)).roles(MachineConstants.OLE_ADMIN_GROUP).build());
		LOG.info("Add authentication for {}", gatewayUname );

      StringTokenizer shippensburgTokenizer = new StringTokenizer(authShippensburg, ":");
      String shippensburgUname = shippensburgTokenizer.nextToken();
      String shippensburgPassword = shippensburgTokenizer.nextToken();
      manager.createUser(User.withUsername(shippensburgUname).password(bCryptPasswordEncoder.encode(shippensburgPassword)).roles(MachineConstants.SHIPPENSBURG_GROUP).build());
      LOG.info("Add authentication for {}", gatewayUname );

    	StringTokenizer oleTokenizer = new StringTokenizer(authOle, ":");
		String oleUname = oleTokenizer.nextToken();
		String olePassword = oleTokenizer.nextToken();
		manager.createUser(User.withUsername(oleUname).password(bCryptPasswordEncoder.encode(olePassword)).roles(MachineConstants.OLE_CLIENT_GROUP).build());
		LOG.info("Add authentication for {}", oleUname );
		
		StringTokenizer csMobileTokenizer = new StringTokenizer(authClearSkyMobile, ":");
		String csMobileUname = csMobileTokenizer.nextToken();
		String csMobilePassword = csMobileTokenizer.nextToken();
		manager.createUser(User.withUsername(csMobileUname).password(bCryptPasswordEncoder.encode(csMobilePassword)).roles(MachineConstants.CLEARSKY_MOBILE_CLIENT_GROUP, MachineConstants.CLEARSKY_MOBILE_GROUP).build());
		LOG.info("Add authentication for {}", oleUname );

	 	StringTokenizer pcsTokenizer = new StringTokenizer(authPcs, ":");
		String pcsUname = pcsTokenizer.nextToken();
		String pcsPassword = pcsTokenizer.nextToken();
		manager.createUser(User.withUsername(pcsUname).password(bCryptPasswordEncoder.encode(pcsPassword)).roles(MachineConstants.PCS_CLIENT_GROUP).build());
		LOG.info("Add authentication for {}", pcsUname );
		
	 	StringTokenizer mfgTokenizer = new StringTokenizer(authMfg, ":");
		String mfgUname = mfgTokenizer.nextToken();
		String mfgPassword = mfgTokenizer.nextToken();
		manager.createUser(User.withUsername(mfgUname).password(bCryptPasswordEncoder.encode(mfgPassword)).roles(MachineConstants.OLE_CLIENT_GROUP).build());
		LOG.info("Add authentication for {}", mfgUname );
		
		StringTokenizer csApimTokenizer = new StringTokenizer(authClearApim, ":");
		String csApimUname = csApimTokenizer.nextToken();
		String csApimPassword = csApimTokenizer.nextToken();
		manager.createUser(User.withUsername(csApimUname).password(bCryptPasswordEncoder.encode(csApimPassword)).roles(MachineConstants.CLEARSKY_APIM_GROUP).build());
		LOG.info("Add authentication for {}", csApimUname );
		
		StringTokenizer ionTokenizer = new StringTokenizer(authIon, ":");
		String ionUname = ionTokenizer.nextToken();
		String ionPassword = ionTokenizer.nextToken();
		manager.createUser(User.withUsername(ionUname).password(bCryptPasswordEncoder.encode(ionPassword)).roles(MachineConstants.ION_CLIENT_GROUP).build());
		LOG.info("Add authentication for {}", ionUname );

		StringTokenizer ausaTokenizer = new StringTokenizer(authAusa, ":");
		String ausaUname = ausaTokenizer.nextToken();
		String ausaPassword = ausaTokenizer.nextToken();
		manager.createUser(User.withUsername(ausaUname).password(bCryptPasswordEncoder.encode(ausaPassword)).roles(MachineConstants.AUSA_GROUP).build());
		LOG.info("Add authentication for {}", ausaUname );

        return manager;
    }

    /* Deprecated 
    @Bean
    SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(new AntPathRequestMatcher("/swagger-ui/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/v3/api-docs/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/swagger-ui.html")).permitAll()  	
                .requestMatchers(new AntPathRequestMatcher("/status")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/api/v1/auth/check")).permitAll()
                //.requestMatchers(new AntPathRequestMatcher("/api/v1/mock")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/actuator/prometheus")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/defect/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/manuals/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/manuals/login")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/images/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/js/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/api/v1/inspection/machines/load")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/api/v1/inspection/cleanup")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/amrs/links")).permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(Customizer.withDefaults())
            .build();
    }
    */
    
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
      http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
          .requestMatchers(
              "/swagger-ui/**",
              "/v3/api-docs/**",
              "/swagger-ui.html",
              "/status",
              "/api/v1/auth/check",
              "/actuator/prometheus",
              "/defect/**",
              "/manuals/**",
              "/manuals/login",
              "/images/**",
              "/css/**",
              "/js/**",              
              "/amrs/links",
              "/stream/**",
              "/api/v1/inspection/complete/stream"
          ).permitAll()
          // Example: method + pattern
          //.requestMatchers(HttpMethod.GET, "/products/**").permitAll()

          // everything else must be authenticated
          .anyRequest().authenticated()
        )
        .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .httpBasic(Customizer.withDefaults());
      return http.build();
    }


    @Bean
    BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
