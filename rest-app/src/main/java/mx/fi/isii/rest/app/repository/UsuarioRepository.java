/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.fi.isii.rest.app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.*;
import mx.fi.isii.rest.app.model.Usuario;

/**
 *
 * @author jcs
 */
@ApplicationScoped
public class UsuarioRepository {
    private List<Usuario> usuarios  = new ArrayList<>();
    Random rand = new Random();
    
    public List<Usuario> getUsuarios(){
        return usuarios;
    }
    
    public void addUsuario(Usuario usu){
        usu.setId(rand.nextInt(10000));
        usuarios.add(usu);
    }
    
    public Optional<Usuario> findUsuario(Integer id){
        return usuarios.stream().filter(u -> u.getId().equals(id)).findFirst();
    }
}
