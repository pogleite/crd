package pogleite.crud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import lombok.extern.java.Log;

@Log
//@SpringBootApplication
//@EnableScheduling
//@EnableCaching
@EnableAutoConfiguration
@ComponentScan({ "pogleite.crud" })
@Configuration
public class CrudApplication { 


	public static void main(String[] args) {
		SpringApplication.run(CrudApplication.class, args);
	}

	
}
