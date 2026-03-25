package com.exemplo.usuariologinapp.controller;

import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import com.exemplo.usuariologinapp.dto.UserRequest;
import com.exemplo.usuariologinapp.model.User;
import com.exemplo.usuariologinapp.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {
    
	private UserService userService;
    
    private AuthController(UserService userService) {
		this.userService = userService;
	}

    @Autowired
    private LocaleResolver localeResolver;

    @GetMapping({"/login", "/"})
    public String loginPage(HttpSession session, HttpServletRequest request, HttpServletResponse response) {
        // Detecta Accept-Language do navegador
        Locale sessionLocale = (Locale) session.getAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME);
        if (sessionLocale == null) {
            String acceptLang = request.getHeader("Accept-Language");
            String lang = "pt";
            if (acceptLang != null && acceptLang.toLowerCase().startsWith("en")) {
                lang = "en";
            }
            Locale locale = new Locale(lang);
            session.setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, locale);
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, Model model, HttpSession session, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {
        Optional<User> userOpt = userService.authenticate(username, password);
        if (userOpt.isPresent()) {
            session.setAttribute("user", userOpt.get());
            // Define o idioma da sessão conforme o usuário
            // Normaliza o valor para 'pt' ou 'en' apenas
            String lang = userOpt.get().preferredLanguage() != null ? userOpt.get().preferredLanguage() : "pt";
            if (lang != null && lang.startsWith("pt")) lang = "pt";
            if (lang != null && lang.startsWith("en")) lang = "en";
            localeResolver.setLocale(request, response, new java.util.Locale(lang));
            return "redirect:/home";
        }
		model.addAttribute("error", "Usuário ou senha inválidos");
		return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(UserRequest userRequest, Model model) {
        boolean success = userService.register(userRequest.toUser());
        if (success) {
            return "redirect:/login?registered";
        }
		model.addAttribute("error", "Usuário ou e-mail já cadastrado");
		return "register";
    }

    @RequestMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}