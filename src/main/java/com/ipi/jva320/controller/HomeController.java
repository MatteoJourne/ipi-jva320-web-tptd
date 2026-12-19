package com.ipi.jva320.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.ipi.jva320.exception.SalarieException;
import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;

import jakarta.persistence.EntityExistsException;

@Controller
public class HomeController {

    @Autowired
    private SalarieAideADomicileService salarieAideADomicileService;
    
    @GetMapping(value = "/")
    public String home(final ModelMap model){ 
        model.put("nbSalarier", salarieAideADomicileService.countSalaries());
        return "home";
    }

    @GetMapping(value = "/salaries/{id}")
    public String detail_Salarie(final ModelMap model, @PathVariable(value = "id") Long id){ 
        model.put("nbSalarier", salarieAideADomicileService.countSalaries());
        model.put("link_form", id);

        SalarieAideADomicile salarie = salarieAideADomicileService.getSalarie(id);
        model.put("salarie", salarie);

        String erreur_result = null;
        String erreur_champ = null;
        model.put("erreur_champ", erreur_result);
        model.put("erreur_result", erreur_champ);

        return "detail_Salarie";
    }

    @GetMapping(value = "/salaries/aide/new")
    public String creer_Salarie_form(final ModelMap model){ 
        model.put("nbSalarier", salarieAideADomicileService.countSalaries());
        model.put("link_form", "aide/new");

        model.put("salarie", null);

        String erreur_result = null;
        String erreur_champ = null;
        model.put("erreur_champ", erreur_result);
        model.put("erreur_result", erreur_champ);

        return "detail_Salarie";
    }

    @PostMapping(value = "/salaries/{id}")
    public String modifier_Salarie(SalarieAideADomicile modif, BindingResult result, final ModelMap model){
        String erreur_result = null;
        String erreur_champ = null;

        if (result.hasErrors()) {
            // Une erreur de conversion ou de binding a été détectée
            model.addAttribute("erreur_champ", "Certains champs contiennent des valeurs invalides.");
            return "redirect:/salaries/"+modif.getId();
        }
        
        try {
            salarieAideADomicileService.updateSalarieAideADomicile(modif);
        } catch (Exception e) {
            erreur_champ = e.getMessage();
        }

        model.put("erreur_champ", erreur_result);
        model.put("erreur_result", erreur_champ);

        return "redirect:/salaries/"+modif.getId();
    }

    @PostMapping(value = "/salaries/aide/new")
    public String creer_Salarie(SalarieAideADomicile nouv, BindingResult result, final ModelMap model){
        String erreur_result = null;
        String erreur_champ = null;

        if (result.hasErrors()) {
            // Une erreur de conversion ou de binding a été détectée
            model.addAttribute("erreur_champ", "Certains champs contiennent des valeurs invalides.");
            return "redirect:/salaries/aide/new";
        }
        
        try {
            salarieAideADomicileService.creerSalarieAideADomicile(nouv);
        } catch (Exception e) {
            erreur_champ = e.getMessage();
        }

        model.put("erreur_champ", erreur_result);
        model.put("erreur_result", erreur_champ);
        
        return "redirect:/salaries/"+nouv.getId();
    }

    @GetMapping(value = "/salaries")
    public String liste_Salarie(
        @RequestParam(value = "nom", required = false) String nom,
        @RequestParam(value = "page", defaultValue = "0") int page,
        @RequestParam(value = "size", defaultValue = "10") int size,
        @RequestParam(value = "sortProperty", defaultValue = "id") String sortProperty,
        @RequestParam(value = "sortDirection", defaultValue = "ASC") String sortDirection,
        ModelMap model) throws SalarieException {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDirection), sortProperty));

        if (nom == null || nom.trim().isEmpty()) {
            model.put("salaries_list", salarieAideADomicileService.getSalaries(pageable));
            model.put("nbSalarier", salarieAideADomicileService.countSalaries());
        }
        else{
            Page<SalarieAideADomicile> liste = salarieAideADomicileService.getSalaries(nom, pageable);

            if (liste.getTotalElements()==0){
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Le salarié "+nom+" est introuvable.");
            }
            model.put("salaries_list", liste);
            model.put("nbSalarier", liste.getTotalElements());
        }

        return "list";
    }

    @GetMapping(value = "/salaries/{id}/delete")
    public String delete_Salarie(final ModelMap model, @PathVariable(value = "id") Long id){ 
        
        String erreur_result = null;
        String erreur_champ = null;
        
        try {
            salarieAideADomicileService.deleteSalarieAideADomicile(id);
        } catch (Exception e) {
            erreur_champ = e.getMessage();
        }

        model.put("erreur_champ", erreur_result);
        model.put("erreur_result", erreur_champ);

        return "redirect:/salaries";
    }

}
