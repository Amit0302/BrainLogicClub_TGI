package in.ac.trident.blc.main.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {
	@Value("${file.resource-locations}")
	private String resourceLocations;

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// This now maps the URL path "/blc/images/**" to your physical folder.
		registry.addResourceHandler("/blc/images/**").addResourceLocations(resourceLocations); // For local
																								// development
		// .addResourceLocations("file:/opt/blc/uploads/"); // For the server
	}
}
