package com.ipi.jva320.controller;

import java.time.LocalDate;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
        model.put("salarie_id", id);
        model.put("salarie_nom", salarie.getNom());
        model.put("salarie_mois_en_cours", salarie.getMoisEnCours());
        model.put("salarie_mois_debut_contrat", salarie.getMoisDebutContrat());
        model.put("joursTravaillesAnneeNMoins1", salarie.getJoursTravaillesAnneeNMoins1());
        model.put("congesPayesAcquisAnneeNMoins1", salarie.getCongesPayesAcquisAnneeNMoins1());
        model.put("congesPayesPrisAnneeNMoins1", salarie.getCongesPayesPrisAnneeNMoins1());
        model.put("joursTravaillesAnneeN", salarie.getJoursTravaillesAnneeN());
        model.put("congesPayesAcquisAnneeN", salarie.getCongesPayesAcquisAnneeN());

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

        model.put("salarie_id", null);
        model.put("salarie_nom", null);
        model.put("salarie_mois_en_cours", null);
        model.put("salarie_mois_debut_contrat", null);
        model.put("joursTravaillesAnneeNMoins1", null);
        model.put("congesPayesAcquisAnneeNMoins1", null);
        model.put("congesPayesPrisAnneeNMoins1", null);
        model.put("joursTravaillesAnneeN", null);
        model.put("congesPayesAcquisAnneeN", null);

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
    public String liste_Salarie(final ModelMap model){ 
        model.put("salaries_list", salarieAideADomicileService.getSalaries());
        model.put("nbSalarier", salarieAideADomicileService.countSalaries());

        return "list";
    }
}
