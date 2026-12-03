package com.clinica.persistencia;

import com.clinica.modelo.ConfiguracionClinica;
import com.clinica.modelo.Convenio;
import com.clinica.modelo.Usuario;
import com.clinica.modelo.TipoItem;
import com.clinica.util.Seguridad;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Datos con los que se crean los archivos JSON la primera vez que corre el
 * sistema (o si alguien borra la carpeta "datos"). Son los mismos productos,
 * precios y existencias que tenía la pantalla original.
 */
public final class DatosIniciales {

    private DatosIniciales() {
    }

    public static List<ItemDto> catalogo() {
        String p = TipoItem.PRODUCTO.name();
        String m = TipoItem.SERVICIO_MEDICO.name();
        String e = TipoItem.SERVICIO_ESTETICO.name();
        List<ItemDto> items = new ArrayList<>();
        items.add(new ItemDto("PROD-001", p, "Alimento premium (Adulto) 25kg", "899.00", "pieza", "t1.png"));
        items.add(new ItemDto("PROD-002", p, "Alimento a granel (kg)", "60.00", "kg", "t2.png"));
        items.add(new ItemDto("PROD-003", p, "Collar ajustable", "75.00", "pieza", "t3.png"));
        items.add(new ItemDto("PROD-004", p, "Juguete de hueso", "50.00", "pieza", "t4.png"));
        items.add(new ItemDto("PROD-005", p, "Transportadora portátil", "280.00", "pieza", "t5.png"));
        items.add(new ItemDto("PROD-006", p, "Shampoo dermatológico", "90.00", "pieza", "t6.png"));
        items.add(new ItemDto("PROD-007", p, "Torre rascadora para gato", "450.00", "pieza", "t7.png"));
        items.add(new ItemDto("PROD-008", p, "Rueda de ejercicio para roedor", "180.00", "pieza", "t8.png"));
        items.add(new ItemDto("MED-001", m, "Consulta General", "500.00", null, "t2.1.png"));
        items.add(new ItemDto("MED-002", m, "Aplicación de Vacuna", "250.00", null, "t2.2.png"));
        items.add(new ItemDto("MED-003", m, "Desparacitación", "180.00", null, "t2.3.png"));
        items.add(new ItemDto("MED-004", m, "Limpieza dental (Profilaxis)", "500.00", null, "t2.4.jpeg"));
        items.add(new ItemDto("EST-001", e, "Baño y corte", "300.00", null, "t3.1.png"));
        items.add(new ItemDto("EST-002", e, "Baño", "150.00", null, "t3.2.png"));
        items.add(new ItemDto("EST-003", e, "Corte", "180.00", null, "t3.3.png"));
        items.add(new ItemDto("EST-004", e, "Corte de uñas", "120.00", null, "t3.4.png"));
        return items;
    }

    public static Map<String, Integer> inventario() {
        Map<String, Integer> stock = new LinkedHashMap<>();
        stock.put("PROD-001", 12);
        stock.put("PROD-002", 35);
        stock.put("PROD-003", 8);
        stock.put("PROD-004", 6);
        stock.put("PROD-005", 5);
        stock.put("PROD-006", 10);
        stock.put("PROD-007", 3);
        stock.put("PROD-008", 7);
        return stock;
    }

    /** Usuario inicial: admin / 1234 (la contraseña se guarda como hash, nunca en texto). */
    public static List<Usuario> usuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(Seguridad.crearUsuario(
                "admin", "Administrador", "ADMIN", "1234"));
        return usuarios;
    }

    public static ConfiguracionClinica configuracion() {
        ConfiguracionClinica c = new ConfiguracionClinica();
        c.getMedicos().addAll(List.of("Dra. Ana Torres", "Dr. Luis Herrera", "Dra. Sofía Ramírez"));
        for (int hora = 9; hora < 18; hora++) {
            c.getHorarios().add(String.format("%02d:00 - %02d:00", hora, hora + 1));
        }
        c.getTamanos().addAll(List.of("Pequeño", "Mediano", "Grande", "Extra grande"));
        c.getConvenios().add(new Convenio("SIN", "Sin descuento", 0));
        c.getConvenios().add(new Convenio("REFUGIO", "Convenio con refugio", 10));
        c.getConvenios().add(new Convenio("RESCATE", "Convenio con asociación de rescate", 15));
        return c;
    }
}
