
package com.example.reparaciones_sevilla.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.reparaciones_sevilla.model.Aparato;
import com.example.reparaciones_sevilla.model.Averia;
import com.example.reparaciones_sevilla.model.EstadoAveria;
import com.example.reparaciones_sevilla.model.Marca;
import com.example.reparaciones_sevilla.model.Usuario;
import com.example.reparaciones_sevilla.repository.AparatoRepository;
import com.example.reparaciones_sevilla.repository.AveriaRepository;
import com.example.reparaciones_sevilla.repository.MarcaRepository;
import com.example.reparaciones_sevilla.repository.UsuarioRepository;

/**
 * Carga datos iniciales al arrancar la aplicación para poder probar desde el primer
 * minuto la paginación, la ordenación y el filtrado sin tener que insertar 30 filas a mano.
 *
 * ¿Por qué CommandLineRunner en lugar de data.sql?
 * Con spring.jpa.hibernate.ddl-auto=update, la base de datos conserva los registros entre
 * reinicios. Un script data.sql con INSERT fijos fallaría en el segundo arranque por
 * duplicar claves únicas. Comprobar count() == 0 hace que la precarga sea idempotente:
 * solo se ejecuta la primera vez que la tabla está vacía.
 * Si se reinicia la aplicación, count() > 0 y no se duplican registros.
 */

@Component
public class DatosInicialesRunner implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final AveriaRepository averiaRepository;
    private final AparatoRepository aparatoRepository;
    private final MarcaRepository marcaRepository;

    public DatosInicialesRunner(
            UsuarioRepository usuarioRepository,
            AveriaRepository averiaRepository,
            AparatoRepository aparatoRepository,
            MarcaRepository marcaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.averiaRepository = averiaRepository;
        this.aparatoRepository = aparatoRepository;
        this.marcaRepository = marcaRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (marcaRepository.count() == 0) {
            Marca bosch = crearMarca("Bosch", "bosch", "Línea blanca y electrodomésticos Bosch");
            Marca samsung = crearMarca("Samsung", "samsung", "Electrodomésticos y electrónica Samsung");
            Marca lg = crearMarca("LG", "lg", "Lavadoras, frigoríficos y climatización LG");
            marcaRepository.saveAll(List.of(bosch, samsung, lg));
        }

        if (aparatoRepository.count() == 0) {
            List<Marca> marcas = marcaRepository.findAllByOrderByNombreAsc();
            Aparato lavadora = crearAparato("Lavadora", "lavadora", "Revisión de tambor, bomba y desagüe", Set.copyOf(marcas));
            Aparato nevera = crearAparato("Frigorífico", "frigorifico", "Compresor, termostato y juntas", Set.copyOf(marcas));
            Aparato horno = crearAparato("Horno", "horno", "Resistencias, ventilación y termopar", Set.copyOf(marcas));
            aparatoRepository.saveAll(List.of(lavadora, nevera, horno));
        }

        if (usuarioRepository.count() == 0) {
            Usuario ana = crearUsuario("Ana García", "Calle Sierpes 12", "954100001", "600100001", "ana@ejemplo.com", false);
            Usuario carlos = crearUsuario("Carlos Ruiz", "Av. Constitución 24", "954100002", "600100002", "carlos@ejemplo.com", false);
            Usuario tecnico = crearUsuario("Elena Admin", "Calle Betis 8", "954100003", "600100003", "elena@ejemplo.com", true);
            // Usuario sin averías para comprobar un borrado limpio (200/302) frente a uno con hijos (409).
            Usuario sinAverias = crearUsuario("Lucía Libre", "Plaza Nueva 5", "954100004", "600100004", "lucia@ejemplo.com", false);
            usuarioRepository.saveAll(List.of(ana, carlos, tecnico, sinAverias));
        }

        if (averiaRepository.count() == 0) {
            List<Usuario> usuarios = usuarioRepository.findAllByOrderByNombreAsc();
            Usuario u1 = usuarios.get(0);
            Usuario u2 = usuarios.size() > 1 ? usuarios.get(1) : u1;
            Usuario u3 = usuarios.size() > 2 ? usuarios.get(2) : u1;

            EstadoAveria[] estados = EstadoAveria.values();
            Usuario[] autores = {u1, u2, u3};
            String[] tipos = {"Lavadora", "Frigorífico", "Horno", "Lavavajillas", "Microondas", "Secadora"};
            String[] marcas = {"Bosch", "Samsung", "LG"};

            for (int i = 1; i <= 24; i++) {
                Averia averia = new Averia();
                averia.setUsuario(autores[i % autores.length]);
                averia.setElectrodomestico(tipos[i % tipos.length]);
                averia.setMarca(marcas[i % marcas.length]);
                averia.setDescripcionAveria("Incidencia #" + i + " reportada en el domicilio del cliente.");
                averia.setSolucion(i % 2 == 0 ? "Revisión de componente y prueba de funcionamiento." : null);
                averia.setCoste(BigDecimal.valueOf(15 + (i * 2L)));
                averia.setImporte(BigDecimal.valueOf(45 + (i * 5L)));
                averia.setEstado(estados[i % estados.length]);
                averia.setFecha(LocalDateTime.now().minusDays(25 - i));
                averiaRepository.save(averia);
            }
        }
    }

    private Usuario crearUsuario(
            String nombre,
            String direccion,
            String telefono,
            String movil,
            String email,
            boolean esAdmin) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setDireccion(direccion);
        u.setTelefono(telefono);
        u.setMovil(movil);
        u.setEmail(email);
        u.setPassword("");
        u.setEsAdmin(esAdmin);
        return u;
    }

    private Marca crearMarca(String nombre, String slug, String textoMarca) {
        Marca m = new Marca();
        m.setNombre(nombre);
        m.setSlug(slug);
        m.setTextoMarca(textoMarca);
        return m;
    }

    private Aparato crearAparato(String nombre, String slug, String textoEspecifico, Set<Marca> marcas) {
        Aparato a = new Aparato();
        a.setNombre(nombre);
        a.setSlug(slug);
        a.setTextoEspecifico(textoEspecifico);
        a.setMarcas(marcas);
        return a;
    }
}
