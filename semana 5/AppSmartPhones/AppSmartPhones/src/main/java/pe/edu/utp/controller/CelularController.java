package pe.edu.utp.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import pe.edu.utp.model.Celular;
import pe.edu.utp.service.CelularService;
import org.springframework.web.bind.annotation.GetMapping;



@Controller 
@RequestMapping("celulares")
public class CelularController {
   
    private final CelularService celularService;
    public CelularController(CelularService celularService){
        this.celularService=celularService;
    }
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





