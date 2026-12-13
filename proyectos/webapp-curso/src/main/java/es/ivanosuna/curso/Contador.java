package es.ivanosuna.curso;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Lo que vive en la sesion. Serializable porque si no, WebLogic no puede replicarla al servidor secundario. */
public class Contador implements Serializable {

    private static final long serialVersionUID = 1L;

    private int visitas;
    private final List<String> servidores = new ArrayList<>();

    public int sumar(String servidor) {
        visitas++;
        servidores.add(servidor);
        return visitas;
    }

    public int getVisitas() {
        return visitas;
    }

    public List<String> getServidores() {
        return servidores;
    }
}
