package es.uvigo.esei.tfg.common.media;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import es.uvigo.esei.tfg.common.rest.BaseResource;
import es.uvigo.esei.tfg.common.security.Secured;

/**
 * REST resource for uploading and serving recipe/step images.
 */
@Path("/images")
@Produces(MediaType.APPLICATION_JSON)
public class ImageResource extends BaseResource {

    private final static Logger LOG = Logger.getLogger(ImageResource.class.getName());

    private final ImageStorageService storageService;

    public ImageResource() {
        this.storageService = new ImageStorageService();
    }

    ImageResource(ImageStorageService storageService) {
        this.storageService = storageService;
    }

    /**
     * Uploads an image file and returns the generated path it was stored under.
     *
     * @param fileContent the uploaded file content.
     * @param fileDetail  metadata about the uploaded file (original name, etc).
     * @return A Response containing the generated file path, or an error message.
     */
    @POST
    @Secured
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response upload(
        @FormDataParam("file") InputStream fileContent,
        @FormDataParam("file") FormDataContentDisposition fileDetail
    ) {
        if (fileContent == null || fileDetail == null) {
            return badRequest("No file provided");
        }

        try {
            final String storedFileName = storageService.store(fileContent, fileDetail.getFileName());

            final Map<String, String> body = new HashMap<>();
            body.put("path", storedFileName);
            return ok(body);

        } catch (IllegalArgumentException iae) {
            return badRequest(iae.getMessage());

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error storing uploaded image", e);
            return internalServerError("Internal server error while storing image");
        }
    }

    /**
     * Serves a previously uploaded image by its stored file name.
     *
     * @param filename the stored file name.
     * @return A Response streaming the image content, or a 404 if not found.
     */
    @GET
    @Path("/{filename}")
    public Response get(@PathParam("filename") String filename) {
        final File file = storageService.resolve(filename);

        if (file == null || !file.exists()) {
            return notFound("Image not found");
        }

        return Response.ok(file, storageService.contentTypeOf(filename)).build();
    }

}