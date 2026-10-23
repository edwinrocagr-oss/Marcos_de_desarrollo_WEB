package pe.edu.utp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pe.edu.utp.model.Celular;
@Repository
public interface CelularRepository extends JpaRepository<Celular, String>{
 //Método para buscar por numero serie
 Optional<Celular> findByNumeroSerie(String numeroSerie);
 //Verificar si existe celular
 boolean existsByNumeroSerie(String numeroSerie);
 //Eliminar por número de serie
 void deleteByNumeroSerie(@Param("numeroSerie") String numeroSerie);

 //Método de búsquda personalizada
 List<Celular> findByMarca(String marca);
}
