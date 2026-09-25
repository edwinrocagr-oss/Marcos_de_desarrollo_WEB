package pe.edu.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import pe.edu.utp.model.Celular;
import pe.edu.utp.service.CelularService;
import org.springframework.web.bind.annotation.GetMapping;



@Controller 
@RequestMapping("celulares")
public class CelularController {
    @Autowired 
    private CelularService celularService;

    @GetMapping("/lista")
    public String listarCelulares(Model model){
        model.addAttribute("celulares",celularService.listarTodos());
        return "lista";
    }
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model){
        model.addAttribute("celular",new Celular());
        model.addAttribute("accion","nuevo");
        return "formulario";
    }
}





