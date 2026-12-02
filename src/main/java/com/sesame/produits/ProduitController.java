package com.sesame.produits;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

	private final ProduitRepository repository;

	public ProduitController(ProduitRepository repository) {
		this.repository = repository;
	}

	@GetMapping
	public List<Produit> lister(@RequestParam(required = false) String nom) {
		if (nom != null) {
			return repository.findByNomContaining(nom);
		}
		return repository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Produit> lire(@PathVariable Long id) {
		return repository.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Produit> creer(@Valid @RequestBody Produit produit) {
		produit.setId(null);
		return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(produit));
	}

	@PutMapping("/{id}")
	public ResponseEntity<Produit> modifier(@PathVariable Long id, @Valid @RequestBody Produit produit) {
		if (!repository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		produit.setId(id);
		return ResponseEntity.ok(repository.save(produit));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> supprimer(@PathVariable Long id) {
		if (!repository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		repository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
