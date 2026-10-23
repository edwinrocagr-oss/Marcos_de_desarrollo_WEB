package pe.edu.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.edu.utp.model.Celular;
import pe.edu.utp.service.CelularService;

import java.util.Optional;

@Controller
@RequestMapping("celulares")
public class CelularController {

    @Autowired
    private CelularService celularService;

    @GetMapping("/lista")
    public String listarCelulares(Model model) {
        model.addAttribute("celulares", celularService.listarTodos());
        return "lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("celular", new Celular());
        model.addAttribute("accion", "nuevo");
        return "formulario";
    }

    @PostMapping("/guardar")
    public String guardarCelular(@ModelAttribute Celular celular,
                                 RedirectAttributes redirectAttributes,
                                 @RequestParam(value = "accion", required = false) String accion) {
        if ("nuevo".equals(accion) && celularService.existe(celular.getNumeroSerie())) {
            redirectAttributes.addFlashAttribute("error",
                    "Ya existe un celular con ese número de serie");
            return "redirect:/celulares/nuevo";
        }
        celularService.guardar(celular);
        redirectAttributes.addFlashAttribute("mensaje", "Celular guardado exitosamente");
        return "redirect:/celulares/lista";
    }

    //VER detalle
    @GetMapping("/ver/{id}")
    public String verCelular(@PathVariable("id") String numeroSerie,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Optional<Celular> celular = celularService.buscarPorNumeroSerie(numeroSerie);
        if (celular.isPresent()) {
            model.addAttribute("celular", celular.get());
            return "detalle";
        }
        redirectAttributes.addFlashAttribute("error", "Celular no encontrado");
        return "redirect:/celulares/lista";
    }

    //EDITAR: mostrar formulario con datos
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") String numeroSerie,
                                          Model model,
                                          RedirectAttributes redirectAttributes) {
        Optional<Celular> celular = celularService.buscarPorNumeroSerie(numeroSerie);
        if (celular.isPresent()) {
            model.addAttribute("celular", celular.get());
            model.addAttribute("accion", "editar");
            return "formulario";
        }
        redirectAttributes.addFlashAttribute("error", "Celular no encontrado");
        return "redirect:/celulares/lista";
    }

    //ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminarCelular(@PathVariable("id") String numeroSerie,
                                  RedirectAttributes redirectAttributes) {
        Optional<Celular> celular = celularService.buscarPorNumeroSerie(numeroSerie);
        if (celular.isPresent()) {
            celularService.eliminar(numeroSerie);
            redirectAttributes.addFlashAttribute("mensaje", "Celular eliminado exitosamente");
        } else {
            redirectAttributes.addFlashAttribute("error", "Celular no encontrado");
        }
        return "redirect:/celulares/lista";
    }
}