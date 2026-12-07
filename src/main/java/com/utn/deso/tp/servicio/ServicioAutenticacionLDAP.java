package com.utn.deso.tp.servicio;

public interface ServicioAutenticacionLDAP {

    Boolean autenticar(String usuario, String contrasenia);
}
