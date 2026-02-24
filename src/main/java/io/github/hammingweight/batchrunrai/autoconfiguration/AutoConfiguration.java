package io.github.hammingweight.batchrunrai.autoconfiguration;

import org.mlflow.tracking.MlflowClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AutoConfiguration {

	@Bean
	MlflowClient mlflowClient() {
		return new MlflowClient("http://localhost:5000");
	}

}
