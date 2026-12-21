package com.alexgit95.santatrackr.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourStop;
import com.alexgit95.santatrackr.service.AnchorInput;
import com.alexgit95.santatrackr.service.TourPlaces;
import com.alexgit95.santatrackr.service.TourService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    @Mock
    private TourService tourService;

    private AdminController controller() {
        return new AdminController(tourService, validator, clock);
    }

    private static DestinationForm destination(String name, double lat, double lon, LocalDateTime arrival) {
        DestinationForm form = new DestinationForm();
        form.setName(name);
        form.setCountry("Pays");
        form.setLatitude(lat);
        form.setLongitude(lon);
        form.setArrival(arrival);
        return form;
    }

    private static TourForm form(DestinationForm... destinations) {
        TourForm form = TourForm.empty();
        form.setDestinations(List.of(destinations));
        return form;
    }

    private static BindingResult noBindingError(TourForm form) {
        return new BeanPropertyBindingResult(form, "form");
    }

    @Test
    void showPrefillsExistingAnchorsInParisTime() {
        Instant arrival = LocalDateTime.of(2026, 12, 24, 21, 0).atZone(TourPlaces.PARIS).toInstant();
        when(tourService.findAnchors()).thenReturn(
                List.of(new TourStop(StopType.ANCHOR, "Paris", "France", 48.8, 2.3, arrival)));
        when(tourService.isStarted(NOW)).thenReturn(false);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller().show(model);

        assertThat(view).isEqualTo("admin");
        TourForm form = (TourForm) model.get("form");
        assertThat(form.getDestinations()).hasSize(3);
        assertThat(form.getDestinations().get(0).getName()).isEqualTo("Paris");
        assertThat(form.getDestinations().get(0).getArrival()).isEqualTo(LocalDateTime.of(2026, 12, 24, 21, 0));
        assertThat(form.getDestinations().get(1).isBlank()).isTrue();
    }

    @Test
    void saveValidFormReplacesTourAndRedirects() {
        TourForm form = form(destination("Paris", 48.8, 2.3, LocalDateTime.of(2026, 12, 24, 21, 0)));

        String view = controller().save(form, noBindingError(form), new ExtendedModelMap());

        assertThat(view).isEqualTo("redirect:/admin?saved");
        ArgumentCaptor<List<AnchorInput>> captor = ArgumentCaptor.forClass(List.class);
        verify(tourService).replace(captor.capture(), eq(NOW));
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).arrival())
                .isEqualTo(LocalDateTime.of(2026, 12, 24, 21, 0).atZone(TourPlaces.PARIS).toInstant());
    }

    @Test
    void saveIgnoresBlankSlots() {
        TourForm form = form(destination("Paris", 48.8, 2.3, LocalDateTime.of(2026, 12, 24, 21, 0)),
                new DestinationForm(), new DestinationForm());

        String view = controller().save(form, noBindingError(form), new ExtendedModelMap());

        assertThat(view).isEqualTo("redirect:/admin?saved");
    }

    @Test
    void saveWithoutDestinationShowsError() {
        TourForm form = TourForm.empty();
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller().save(form, noBindingError(form), model);

        assertThat(view).isEqualTo("admin");
        assertThat((List<?>) model.get("errors")).anyMatch(e -> e.toString().equals("Au moins une destination est requise."));
        verify(tourService, never()).replace(any(), any());
    }

    @Test
    void saveWithIncompleteDestinationShowsBeanValidationErrors() {
        DestinationForm incomplete = new DestinationForm();
        incomplete.setName("Paris");
        TourForm form = form(incomplete);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller().save(form, noBindingError(form), model);

        assertThat(view).isEqualTo("admin");
        assertThat((List<?>) model.get("errors")).anyMatch(e -> e.toString().startsWith("Destination 1 :"));
        verify(tourService, never()).replace(any(), any());
    }

    @Test
    void saveWithOutOfRangeLatitudeIsRejected() {
        TourForm form = form(destination("Nulle part", 95, 2.3, LocalDateTime.of(2026, 12, 24, 21, 0)));
        ExtendedModelMap model = new ExtendedModelMap();

        controller().save(form, noBindingError(form), model);

        assertThat((List<?>) model.get("errors")).anyMatch(e -> e.toString().contains("latitude"));
    }

    @Test
    void saveWithBusinessRuleViolationShowsErrorAndDoesNotSave() {
        TourForm form = form(
                destination("Paris", 48.8, 2.3, LocalDateTime.of(2026, 12, 24, 19, 0)),
                destination("Rome", 41.9, 12.5, LocalDateTime.of(2026, 12, 24, 21, 0)));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller().save(form, noBindingError(form), model);

        assertThat(view).isEqualTo("admin");
        assertThat((List<?>) model.get("errors")).anyMatch(e -> e.toString().contains("ouest"));
        verify(tourService, never()).replace(any(), any());
    }

    @Test
    void saveWithBindingErrorShowsGenericError() {
        TourForm form = TourForm.empty();
        BindingResult binding = new BeanPropertyBindingResult(form, "form");
        binding.rejectValue("destinations", "typeMismatch");
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller().save(form, binding, model);

        assertThat(view).isEqualTo("admin");
        assertThat((List<?>) model.get("errors")).hasSize(1);
        verify(tourService, never()).replace(any(), any());
    }
}
