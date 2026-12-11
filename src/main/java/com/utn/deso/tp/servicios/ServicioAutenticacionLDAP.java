package com.utn.deso.tp.servicios;

public interface ServicioAutenticacionLDAP {

    Boolean autenticar(String usuario, String contrasenia);
}
