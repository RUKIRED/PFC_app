package sample.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Controller
@ControllerAdvice(assignableTypes = WebPageController.class)
public class WebExceptionHandler {
	@ExceptionHandler(IllegalStateException.class)
	public String handleUnauthorized(IllegalStateException ignored) {
		return "redirect:/login";
	}
}
