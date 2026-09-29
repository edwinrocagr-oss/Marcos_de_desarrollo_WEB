package pe.edu.utp.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import pe.edu.utp.model.Celular;

@Repository 
public class CelularRepository {
    private List<Celular> celulares = new ArrayList<>();
    //Método para listar celulares
    public List<Celular> findAll(){
        return new ArrayList<>(celulares);
    }
    //Método para buscar celular por nro. de serie
    public Optional<Celular> findByNumeroSerie(String numeroSerie){
        return celulares.stream().filter(c ->c.getNumeroSerie().equals(numeroSerie)).findFirst();
    }
    //Mpetodo para guardar un objeto
    public void save(Celular celular){
        //Si existe un objeto similar, va actualizar, sino, agrega el objeto
        Optional<Celular> existente = findByNumeroSerie(celular.getNumeroSerie());
        if(existente.isPresent()){
            int index = celulares.indexOf(existente.get());
            celulares.set(index, celular);
        }else{
            celulares.add(celular);
        }
    }
}
