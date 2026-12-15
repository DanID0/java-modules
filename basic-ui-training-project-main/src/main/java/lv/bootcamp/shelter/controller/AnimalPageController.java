package lv.bootcamp.shelter.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.form.AnimalForm;
import org.springframework.ui.Model;
import lv.bootcamp.shelter.service.AnimalService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AnimalPageController {
    private final AnimalService animalService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/animals")
    public String animalPage(Model model) {
        List<AnimalResponse> animals = animalService.findAll();

        model.addAttribute("animals", animals);

        return "animals";
    }

    @GetMapping("/animals/new")
    public String newAnimal(Model model) {
        AnimalForm form = new AnimalForm(null, null, null, null, null, null);
        model.addAttribute("form", form);

        return "animals-new";
    }


    @PostMapping("/animals")
    public String addAnimal(@Valid @ModelAttribute("form") AnimalForm form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "animals-new";
        }

        animalService.createFromForm(form);
        return "redirect:/animals";
    }

    @GetMapping("/login")
    public String login() {
        return "login-page";
    }


}
