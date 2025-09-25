package it.uniroma3.siw.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import it.uniroma3.siw.controller.validator.AuthorValidator;
import it.uniroma3.siw.model.Author;
import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.service.AuthorService;
import it.uniroma3.siw.service.CredentialsService;
import jakarta.validation.Valid;


@Controller
public class AuthorController {
	
	@Autowired AuthorService authorService;
	@Autowired AuthorValidator authorValidator;
	@Autowired CredentialsService credentialsService;
	
	
	@GetMapping("/authors")
	public String showAuthors(Model model) {
		model.addAttribute("authors", this.authorService.findAll());
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		
		if(auth!=null && !(auth instanceof AnonymousAuthenticationToken)) {
			
			UserDetails userDetails =  (UserDetails) auth.getPrincipal();
			Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
			
			//se l'utente autenticato è l'admin posso mostrare il div per aggiungere un libro
			if(credentials.getRole().equals(Credentials.ADMIN_ROLE)) {
				model.addAttribute("isAdmin", true);
			}else {
				model.addAttribute("isAdmin", false);
			}
			
		}
		
		return "authors.html";
	}
	
	@GetMapping("/author/{id}")
	public String getAuthor(@PathVariable("id")Long id, Model model) {
		
		model.addAttribute("author", authorService.getAuthorById(id));
		
		return "author.html";
		
		
	}
	
	@GetMapping("admin/formNewAuthor")
	public String showForm(Model model) {
		model.addAttribute("author", new Author());
		return "admin/formNewAuthor";
	}
	
	@GetMapping("authors/search")
	public String searchAutors(@RequestParam("name")String name, Model model) {
		
		model.addAttribute("authors", authorService.findByNameOrSurname(name));
		
		return "authors.html";
	}
	
	@GetMapping("admin/editAuthors")
	public String showAuthorsForEdit(Model model) {
		model.addAttribute("authors", this.authorService.findAll());
		return "admin/editAuthors.html";
	}
	
	
	@PostMapping("/author")
	public String newAuthor(@Valid @ModelAttribute("author")Author author, BindingResult bindingResult, @RequestParam("photo") MultipartFile photo,
            Model model ) {
	
		authorValidator.validate(author, bindingResult);
		if(bindingResult.hasErrors()) {
			model.addAttribute("author", author);
			return "admin/formNewAuthor.html";
		}
		
		//salvataggio immagine, se presente
		if(!photo.isEmpty()) {
			try {
				String fileName = photo.getOriginalFilename();
		        Path uploadDir = Paths.get("uploads/authors");
		        Files.createDirectories(uploadDir);  // Crea tutta la struttura

		        Path filePath = uploadDir.resolve(fileName);
		        Files.write(filePath, photo.getBytes());
				author.setPhotoFileName(fileName);
				
				
			}catch(IOException e){
				e.printStackTrace();  // Stampa l'errore nella console
			    model.addAttribute("photoUploadError", "Errore durante il caricamento della foto.");
			    model.addAttribute("author", author);
			   
				return "admin/formNewAuthor.html";
			}
		}
		
		
		//salva autore nel DB
		this.authorService.save(author);
		
		return "redirect:/authors";
		
	}

	public AuthorController() {
		// TODO Auto-generated constructor stub
	}

}
