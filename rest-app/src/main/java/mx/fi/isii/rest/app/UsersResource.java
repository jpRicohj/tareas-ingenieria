/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/WebServices/GenericResource.java to edit this template
 */
package mx.fi.isii.rest.app;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Path;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.GenericEntity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mx.fi.isii.rest.app.model.Usuario;
import mx.fi.isii.rest.app.repository.UsuarioRepository;

/**
 * REST Web Service
 *
 * @author jcs
 */
@Path("users")
@RequestScoped
//@Consumes(MediaType.APPLICATION_JSON)
public class UsersResource {
    @Inject
    private UsuarioRepository repo;
    
    /**
     * 
     * @return 
     */
    @GET
    @Path("/all")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response users(){
        GenericEntity<List<Usuario>> entity = new GenericEntity<List<Usuario>>(
        repo.getUsuarios()
        ){};
        
        return Response.ok(entity).build();
        
    }
    
    
    /**
     * 
     * @param usu
     * @return 
     */
    @POST
    @Path("/add")
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response addUsuario(Usuario usu){
        
        //if()
        
        repo.addUsuario(usu);
        
        return Response.ok("el usario " + 
                usu.getNombre()
                + " fue registrado exitosamente!!!").build();
        
    }
    
    
    @GET
    @Path("/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response find(@PathParam("id") Integer id) {
        Optional<Usuario> optUser = repo.findUsuario(id);

        if (optUser.isPresent()) {

            return Response
                    .ok(optUser.get())
                    .build();
        }
        
        return Response.
                status(Response.Status.NOT_FOUND)
            .entity(Map.of("error", "Usuario no encontrado " + id)).build();
    }
    
}
