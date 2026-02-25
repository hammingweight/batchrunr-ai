package io.github.hammingweight.batchrunrai.autoconfiguration;

import org.mlflow.tracking.MlflowClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration class that provides a preconfigured {@link org.mlflow.tracking.MlflowClient}
 * bean for interacting with an MLflow tracking server.  
 *
 * <p>The MLflow client is created using optional host information supplied via
 * properties. If a host is not specified, the default local server address
 * is used. The configuration also creates the experiment if it does not exist.</p>
 */
@Configuration
public class AutoConfiguration {

	@Value("${batchrunr.mlflow.host:#{null}}")
	String mlflowHost;

	@Value("${batchrunr.mlflow.experiment}")
	String experimentName;

	/**
	 * Creates and configures an {@link org.mlflow.tracking.MlflowClient} bean.
	 *
	 * <p>The host and experiment name are injected from Spring properties
	 * (<code>batchrunr.mlflow.host</code> and
	 * <code>batchrunr.mlflow.experiment</code>). If the host property is not set,
	 * the default MLflow tracking URI is used. After the client is instantiated,
	 * the method verifies that the specified experiment exists and is active;
	 * if the experiment does not exist it will be created. An
	 * {@link IllegalStateException} is thrown if the experiment is found in a
	 * non-active lifecycle stage.</p>
	 *
	 * @return a ready-to-use {@link org.mlflow.tracking.MlflowClient}
	 * @throws InterruptedException if the MLflow client initialization is
	 *         interrupted while waiting for the server
	 */
	@Bean
	MlflowClient mlflowClient() throws InterruptedException {
		MlflowClient client;
		if (mlflowHost == null) {
			client = new MlflowClient();
		} else {
			client = new MlflowClient(mlflowHost);
		}

		client.getExperimentByName(experimentName).ifPresentOrElse(e -> {
			if (!e.getLifecycleStage().equalsIgnoreCase("active")) {
				throw new IllegalStateException(String.format("Experiment is in state '%s'", e.getLifecycleStage()));
			}
		}, () -> {
			client.createExperiment(experimentName);
		});

		return client;
	}

}
