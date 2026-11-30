package com.epam.rd.autocode.spring.project.exception;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler({NotFoundException.class, NoResourceFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Exception ex, Model model) {
        log.warn("Resource not found: {}", ex.getMessage());
        model.addAttribute("status", 404);
        model.addAttribute("message", getMessage("error.404"));
        return "error";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        log.warn("Access denied: {}", ex.getMessage());
        model.addAttribute("status", 403);
        model.addAttribute("message", getMessage("error.403"));
        return "error";
    }

    @ExceptionHandler(AlreadyExistException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleAlreadyExist(AlreadyExistException ex, Model model) {
        log.warn("Conflict: {}", ex.getMessage());
        model.addAttribute("status", 409);
        model.addAttribute("message", getMessage("error.409"));
        return "error";
    }

    @ExceptionHandler(ApiException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleApiException(ApiException ex, Model model) {
        log.warn("Business error [{}]: {}", ex.getErrorCode(), ex.getMessage());
        model.addAttribute("status", 400);

        String key = (ex.getErrorCode() != null && !ex.getErrorCode().isBlank())
                ? "error." + ex.getErrorCode()
                : ex.getMessage();
        String localizedMessage = messageSource.getMessage(
                key,
                null,
                ex.getMessage(),
                LocaleContextHolder.getLocale()
        );
        model.addAttribute("message", localizedMessage != null ? localizedMessage : ex.getMessage());
        return "error";
    }

    @ExceptionHandler(AuthException.class)
    public String handleAuthException(AuthException ex) {
        log.warn("Authentication failed [{}]: {}", ex.getErrorCode(), ex.getMessage());
        if ("CODE_ACCOUNT_BLOCKED".equals(ex.getErrorCode())) {
            return "redirect:/login?blocked";
        }
        return "redirect:/login?error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneralException(Exception ex, Model model) {
        log.error("Unhandled exception: ", ex);
        model.addAttribute("status", 500);
        model.addAttribute("message", getMessage("error.500"));
        return "error";
    }

    private String getMessage(String code) {
        return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
    }
}