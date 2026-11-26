package mx.fi.isii.rest.app.resources;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 *
 * @author 
 */
@Path("jee")
public class JakartaEE11Resource {
    
    @GET
    public Response ping(){
        return Response
                .ok("ping Jakarta EE")
                .build();
    }
    
    @POST
    public Response pingPost(){
        return Response
                .ok("ping Jakarta EE - POST")
                .build();
    }
    
    @GET
    @Path("/hello/{nombre}/{paterno}")
    public Response ping2(
            @PathParam("nombre") String nombre,
            @PathParam("paterno") String paterno
    ){
        return Response
                .ok("Hola " + nombre + " - " + paterno)
                .build();
    }
    
    
    @GET
    @Path("/hi")
    public Response ping3(
            @QueryParam("nombre") String nombre,
            @QueryParam("paterno") String paterno
    ){
        return Response
                //.status(Response.Status.UNAUTHORIZED)
                //.entity(this)
                .ok("Hiii " + nombre + " - " + paterno)
                .build();
    }
    
    
    @POST
    @Path("/hi")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response hi(
            @FormParam("nombre") String nombre
    ){
        return Response
                .ok("Hi " + nombre)
                .build();
    }
    
    //Postman
}
