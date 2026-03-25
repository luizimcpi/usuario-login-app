package com.exemplo.usuariologinapp.controller;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;

import com.exemplo.usuariologinapp.model.User;
import com.exemplo.usuariologinapp.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class SettingsController {
    @Autowired
    private UserService userService;
    @Autowired
    private LocaleResolver localeResolver;

    @GetMapping("/settings")
    public String settingsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "settings";
    }

    @PostMapping("/settings")
    public String updateLanguage(@RequestParam("preferredLanguage") String preferredLanguage, HttpSession session, HttpServletRequest request, HttpServletResponse response) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        // Normaliza o valor para 'pt' ou 'en' apenas
        String lang = preferredLanguage;
        if (lang != null && lang.startsWith("pt")) lang = "pt";
        if (lang != null && lang.startsWith("en")) lang = "en";
        userService.updatePreferredLanguage(user.id(), lang);
        // Atualiza o objeto user na sessão
        User updatedUser = new User(user.id(), user.username(), user.password(), user.nome(), user.email(), user.enabled(), lang, user.roles());
        session.setAttribute("user", updatedUser);
        // Atualiza o locale da sessão
        localeResolver.setLocale(request, response, new Locale(lang));
        return "redirect:/settings?success";
    }
}