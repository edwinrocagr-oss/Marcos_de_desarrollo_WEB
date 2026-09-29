package pe.edu.utp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.edu.utp.model.Celular;
import pe.edu.utp.repository.CelularRepository;

@Service
public class CelularService {
    @Autowired 
    private CelularRepository celularRepository;
    //Método para listar celulares
    public List<Celular> listarTodos(){
        return celularRepository.findAll();
    }
    //Método para buscar por numero de serie
    public Optional<Celular> buscarPorNumeroSerie(String numeroSerie){
        return celularRepository.findByNumeroSerie(numeroSerie);
    }
    //Método para guardar celular 
    public void guardar(Celular celular){
        celularRepository.save(celular);
    }
    //Si existe un objeto similar. va actualizar, sino agrega el objeto
    //Seguro no va a correr XDDD
    Optional<Celular>existente = findByNumeroSerie(celular.getNumeroSerie());
    if(existente.isPresent()){
        int index = celulares.indexOf(existente.get());
        celulares.set(index, celular);
    }else{
        celulares.add(celular);
    }
    }
    public boolean exists(String numeroSerie){
        return celulares.stream().anyMatch(c -> c.getNumeroSerie().equals(numeroSerie));
    }
}
