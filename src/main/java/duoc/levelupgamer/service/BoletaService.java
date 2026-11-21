package duoc.levelupgamer.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import duoc.levelupgamer.models.entities.BoletaModel;
import duoc.levelupgamer.repository.BoletaRepository;

@Service 
public class BoletaService {

    @Autowired
    private BoletaRepository boletaRepository;

    public List<BoletaModel> listarTodos(){
        return boletaRepository.findAll();
    }

    public BoletaModel buscarPorId(Integer id){
        return boletaRepository.findById(id).orElse(null);
    }

    public BoletaModel guardar(BoletaModel nuevaBoleta){
        return boletaRepository.save(nuevaBoleta);
    }

    public BoletaModel actualizar(Integer id, BoletaModel datos){
       BoletaModel boleta = buscarPorId(id);
       if (boleta == null){
            return null;
       }
       boleta.setVenta(datos.getVenta());
       boleta.setFecha_emision(datos.getFecha_emision());
       boleta.setMetodo_pago(datos.getMetodo_pago());
       return boletaRepository.save(boleta);
    }

    public boolean eliminar(Integer id){
        if (!boletaRepository.existsById(id)){
            return false;
        }
        boletaRepository.deleteById(id);
        return true;
    }
}