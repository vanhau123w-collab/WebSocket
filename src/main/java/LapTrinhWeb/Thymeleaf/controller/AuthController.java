package LapTrinhWeb.Thymeleaf.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import LapTrinhWeb.Thymeleaf.model.Role;
import LapTrinhWeb.Thymeleaf.model.User;
import LapTrinhWeb.Thymeleaf.service.UserService;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String showLogin(Model model) {
        model.addAttribute("pageTitle", "Đăng Nhập");
        return "login";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("pageTitle", "Đăng Ký");
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute User user, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Đăng Ký");
            return "register";
        }

        // Kiểm tra email đã tồn tại
        if (userService.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email đã được sử dụng!");
            model.addAttribute("user", new User());
            model.addAttribute("pageTitle", "Đăng Ký");
            return "register";
        }

        user.setRole(Role.ROLE_USER);
        userService.registerUser(user);
        model.addAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
        return "redirect:/login?success=true";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin-home";
        } else {
            return "redirect:/user-home";
        }
    }

    @GetMapping("/user-home")
    public String userHome(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("username", authentication.getName());
        model.addAttribute("pageTitle", "Trang Chủ Người Dùng");
        return "user-home";
    }

    @GetMapping("/admin-home")
    public String adminHome(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("username", authentication.getName());
        model.addAttribute("pageTitle", "Trang Chủ Quản Trị");
        return "admin-home";
    }

    @GetMapping("/chat")
    public String chatPage(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("username", authentication.getName());
        model.addAttribute("pageTitle", "Chat Hỗ Trợ");
        return "chat";
    }

    @PostMapping("/admin/promote/{userId}")
    public String promoteToAdmin(@PathVariable Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/login";
        }

        User user = userService.findById(userId);
        if (user != null) {
            user.setRole(Role.ROLE_ADMIN);
            userService.save(user);
        }
        return "redirect:/users";
    }
}
