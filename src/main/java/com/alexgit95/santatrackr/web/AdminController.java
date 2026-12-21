package com.alexgit95.santatrackr.web;

import com.alexgit95.santatrackr.model.TourStop;
import com.alexgit95.santatrackr.service.AnchorInput;
import com.alexgit95.santatrackr.service.TourPlaces;
import com.alexgit95.santatrackr.service.TourService;
import com.alexgit95.santatrackr.service.TourValidator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final TourService tourService;
    private final Validator validator;
    private final Clock clock;

    public AdminController(TourService tourService, Validator validator, Clock clock) {
        this.tourService = tourService;
        this.validator = validator;
        this.clock = clock;
    }

    @GetMapping
    public String show(Model model) {
        model.addAttribute("form", prefill(tourService.findAnchors()));
        model.addAttribute("errors", List.of());
        model.addAttribute("started", tourService.isStarted(clock.instant()));
        return "admin";
    }

    @PostMapping
    public String save(@ModelAttribute("form") TourForm form, BindingResult binding, Model model) {
        List<String> errors = new ArrayList<>();
        if (binding.hasErrors()) {
            errors.add("Saisie invalide : vérifiez les nombres et les dates.");
        } else {
            List<DestinationForm> filled = form.getDestinations().stream().filter(d -> !d.isBlank()).toList();
            for (int i = 0; i < filled.size(); i++) {
                int number = i + 1;
                for (ConstraintViolation<DestinationForm> violation : validator.validate(filled.get(i))) {
                    errors.add("Destination " + number + " : " + violation.getMessage() + ".");
                }
            }
            if (errors.isEmpty()) {
                List<AnchorInput> anchors = filled.stream().map(AdminController::toAnchor).toList();
                errors.addAll(TourValidator.validate(anchors));
                if (errors.isEmpty()) {
                    tourService.replace(anchors, clock.instant());
                    return "redirect:/admin?saved";
                }
            }
        }
        model.addAttribute("errors", errors);
        model.addAttribute("started", tourService.isStarted(clock.instant()));
        return "admin";
    }

    private static AnchorInput toAnchor(DestinationForm form) {
        return new AnchorInput(form.getName().trim(), form.getCountry().trim(), form.getLatitude(),
                form.getLongitude(), form.getArrival().atZone(TourPlaces.PARIS).toInstant());
    }

    private static TourForm prefill(List<TourStop> anchors) {
        List<DestinationForm> destinations = new ArrayList<>();
        for (TourStop anchor : anchors) {
            DestinationForm destination = new DestinationForm();
            destination.setName(anchor.getName());
            destination.setCountry(anchor.getCountry());
            destination.setLatitude(anchor.getLatitude());
            destination.setLongitude(anchor.getLongitude());
            destination.setArrival(LocalDateTime.ofInstant(anchor.getArrivalTime(), TourPlaces.PARIS));
            destinations.add(destination);
        }
        TourForm form = TourForm.empty();
        form.setDestinations(destinations);
        return form;
    }
}
