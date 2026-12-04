package com.atlasos.atlas_os_backend.api.v1.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Hidden
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:swagger-ui/index.html";
    }
}
