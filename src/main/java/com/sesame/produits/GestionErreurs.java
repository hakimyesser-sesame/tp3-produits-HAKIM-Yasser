package com.sesame.produits;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> erreursValidation(MethodArgumentNotValidException ex) {
		Map<String, String> erreurs = new HashMap<>();
		for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
			erreurs.put(erreur.getField(), erreur.getDefaultMessage());
		}
		return ResponseEntity.badRequest().body(erreurs);
	}
}
