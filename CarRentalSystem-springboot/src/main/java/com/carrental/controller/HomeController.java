package com.carrental.controller;

import com.carrental.model.Car;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    /** Static fleet catalog, matching the cars originally hardcoded into fleet.jsp. */
    private static final List<Car> FLEET = List.of(
            new Car("Maruti Suzuki Wagon R", "offer-1-720x480.webp", 1500, 3000),
            new Car("Toyota RAV4 Prime", "offer-2-720x480.webp", 1900, 4800),
            new Car("Honda Civic", "offer-3-720x480.jpg.webp", 2500, 6000),
            new Car("Volkswagen Passat", "offer-4-720x480.jpg", 2100, 5000),
            new Car("Volkswagen Golf", "offer-5-720x480.jpg", 1500, 3400),
            new Car("Ford Mustang", "offer-6-720x480.jpg", 3000, 8000)
    );

    @GetMapping({"/", "/home"})
    public String index() {
        return "index";
    }

    @GetMapping("/fleet")
    public String fleet(Model model) {
        model.addAttribute("cars", FLEET);
        return "fleet";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/team")
    public String team() {
        return "team";
    }

    @GetMapping("/faq")
    public String faq() {
        return "faq";
    }

    @GetMapping("/terms")
    public String terms() {
        return "terms";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error/403";
    }
}
