package es.uvigo.esei.tfg;

import static java.util.stream.Collectors.toSet;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import org.glassfish.jersey.media.multipart.MultiPartFeature;

import es.uvigo.esei.tfg.user.AuthResource;
import es.uvigo.esei.tfg.user.UsersResource;
import es.uvigo.esei.tfg.recipes.RecipeResource;
import es.uvigo.esei.tfg.catalog.CatalogResource;
import es.uvigo.esei.tfg.library.LibraryResource;
import es.uvigo.esei.tfg.common.media.ImageResource;
import es.uvigo.esei.tfg.common.security.JwtAuthenticationFilter;

/**
 * Configuration of the REST application. This class includes the resources and
 * configuration parameter used in the REST API of the application.
 * 
 * @author Miguel Reboiro Jato
 *
 */
@ApplicationPath("/rest/*")
public class EatsilyRestApplication extends Application {
	@Override
	public Set<Class<?>> getClasses() {
		return Stream.of(
			UsersResource.class,
			AuthResource.class,
			JwtAuthenticationFilter.class,
			RecipeResource.class,
			CatalogResource.class,
			LibraryResource.class,
			ImageResource.class,
			MultiPartFeature.class
		).collect(toSet());
	}
	
	@Override
	public Map<String, Object> getProperties() {
		// Activates JSON automatic conversion in JAX-RS
		return Collections.singletonMap(
			"com.sun.jersey.api.json.POJOMappingFeature", true
		);
	}
}
