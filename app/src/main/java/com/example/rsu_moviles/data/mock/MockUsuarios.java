package com.example.rsu_moviles.data.mock;

import com.example.rsu_moviles.data.model.Usuario;
import com.example.rsu_moviles.utils.Constantes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MockUsuarios {
    public static class CuentaMock {
        public final String email;
        public final String password;
        public final String rol;
        public final Usuario usuario;

        public CuentaMock(String email, String password, String rol, Usuario usuario) {
            this.email = email;
            this.password = password;
            this.rol = rol;
            this.usuario = usuario;
        }
    }

    // ArrayList (y no Arrays.asList directo) para poder agregar cuentas desde el Registro
    public static final List<CuentaMock> CUENTAS = new ArrayList<>(Arrays.asList(
            new CuentaMock("conductor@munijlo.gob.pe", "123456", Constantes.ROL_CONDUCTOR,
                    new Usuario(1, "Juan Pérez", "conductor@munijlo.gob.pe")),
            new CuentaMock("maria@email.com", "123456", Constantes.ROL_CIUDADANO,
                    new Usuario(2, "María Torres", "maria@email.com"))
    ));
}
