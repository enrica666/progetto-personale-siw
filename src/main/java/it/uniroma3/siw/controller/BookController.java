package it.uniroma3.siw.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import it.uniroma3.siw.controller.validator.BookValidator;
import it.uniroma3.siw.model.Author;
import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.service.AuthorService;
import it.uniroma3.siw.service.BookService;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.ReviewService;
import it.uniroma3.siw.service.UserService;
import jakarta.validation.Valid;


@Controller
public class BookController {
	
	@Autowired
	private BookService bookService;
	
	@Autowired 
	private BookValidator bookValidator;
	
	@Autowired 
	private AuthorService authorService;
	
	@Autowired 
	private ReviewService reviewService;
	
	@Autowired 
	private UserService userService;
	
	@Autowired 
	private CredentialsService credentialsService;
	
	@GetMapping("/books")
	public String showBooks(Model model) {
		model.addAttribute("books", this.bookService.findAll());
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		
		//se l'utente è autenticato
		if(auth!=null && !(auth instanceof AnonymousAuthenticationToken)) {
			
			UserDetails userDetails =  (UserDetails) auth.getPrincipal();
			Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
			
			//se l'utente autenticato è l'admin posso mostrare il div per aggiungere un libro
			if(credentials.getRole().equals(Credentials.ADMIN_ROLE)) {
				model.addAttribute("isAdmin", true);
			}else {
				model.addAttribute("isAdmin", false);
			}
			
		}else {
			model.addAttribute("isAdmin", false);
		}
		
		
		
		
		return "books.html";
	}
	
	@GetMapping("/book/{id}")
	public String getBook(@PathVariable("id") Long id, Model model) {
		
		Book book = bookService.findBookById(id);
		model.addAttribute("book", book);
		model.addAttribute("reviews", reviewService.findAllByBookId(id));
		
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	    if (auth != null  && !(auth instanceof AnonymousAuthenticationToken)) {
	        String username = ((UserDetails)auth.getPrincipal()).getUsername();
	        
	        Credentials credentials = credentialsService.getCredentials(username);
	        User user = credentials.getUser();

	        boolean alreadyReviewed = reviewService.hasUserReviewedBook(user.getId(), id);
	        if (!alreadyReviewed) {
	            model.addAttribute("review", new Review());
	        }
	        model.addAttribute("alreadyReviewed", alreadyReviewed);
	    }

		
		return "book.html";
	}
	
	
	//cerca libri per nome
	@GetMapping("/books/search")
	public String searchBooks(@RequestParam(name="name", required = false)String title, @RequestParam(name="anno", required = false)Integer year, Model model) {
		
		
		model.addAttribute("books", this.bookService.searchBooks(title, year));
		model.addAttribute("queryTitle", title);
		model.addAttribute("queryYear", year);
		model.addAttribute("booksCount", this.bookService.searchBooks(title, year).size());
		
		return "books.html";
		
		
	}
	
	@GetMapping("admin/formNewBook")
	public String formNewBook(Model model) {
		model.addAttribute("book", new Book());
		return "admin/formNewBook.html";
	}
	
	@PostMapping("admin/book")
	public String newBook(@Valid @ModelAttribute("book")Book book, BindingResult bindingResult, @RequestParam("images") MultipartFile[] imageFiles, Model model) {
		
		// Validazione personalizzata
	    this.bookValidator.validate(book, bindingResult);

	    if (!bindingResult.hasErrors()) {

	        List<String> imagePaths = new ArrayList<>();

	        // Cartella dove salvare le immagini
	        Path uploadDir = Paths.get("uploads/");
	        try {
	            Files.createDirectories(uploadDir); // crea la cartella se non esiste
	        } catch (IOException e) {
	            e.printStackTrace();
	            model.addAttribute("uploadError", "Errore nella creazione della cartella upload");
	            return "formNewBook.html";
	        }

	        // Salva ogni immagine nel filesystem
	        for (MultipartFile image : imageFiles) {
	            if (!image.isEmpty()) {
	                try {
	                    String filename = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
	                    Path filePath = uploadDir.resolve(filename);
	                    Files.write(filePath, image.getBytes());
	                    imagePaths.add(filename);
	                    System.out.println("✔ Immagine salvata: " + filename); // log utile
	                } catch (IOException e) {
	                    e.printStackTrace();
	                    model.addAttribute("uploadError", "Errore nel salvataggio dell'immagine: " + image.getOriginalFilename());
	                    return "formNewBook.html";
	                }
	            }
	        }

	        // Aggiungi i nomi file al libro
	        book.setImageFileNames(imagePaths);

	        // Salva il libro nel DB
	        this.bookService.save(book);

	        return "redirect:/book/" + book.getId(); // usa /book/ con slash
	    } else {
	        return "admin/formNewBook.html";
	    }

	}
	
	@GetMapping("admin/editBooks")
	public String showBooksForEdit(Model model) {
		model.addAttribute("books", this.bookService.findAll());
		return "admin/editBooks.html";
	}
	
	@GetMapping("admin/editBook/{id}")
	public String editBook(@PathVariable("id")Long id, Model model) {
		model.addAttribute("book", this.bookService.findBookById(id));
		model.addAttribute("authors", authorsToAdd(id));
		return "admin/editBook.html";
	}
	
	@GetMapping("admin/removeBook/{id}")
	public String removeBook(@PathVariable("id")Long id, Model model) {
		Book book = this.bookService.findBookById(id);
		this.bookService.deleteBook(book);
		
		model.addAttribute("books", this.bookService.findAll());
		return "admin/editBooks.html";
	}
	
	
	@PostMapping("admin/editBook/{id}/addAuthor")
	public String addAuthorToBook(@PathVariable("id")Long bookId, @RequestParam("authorId")Long authorId, Model model){
		
		Book book = this.bookService.findBookById(bookId);
		Author author =  this.authorService.getAuthorById(authorId);
		
		book.getAuthors().add(author);
		this.bookService.save(book);
		
		model.addAttribute("book", book);
		model.addAttribute("authors", authorsToAdd(bookId));
		
	    return "redirect:/admin/editBook/" + bookId;
	}
	
	@PostMapping("admin/editBook/{id}/removeAuthor")
	public String removeAuthorToBook(@PathVariable("id")Long bookId, @RequestParam("authorId")Long authorId, Model model) {
		
		Book book = this.bookService.findBookById(bookId);
		Author author =  this.authorService.getAuthorById(authorId);
		
		book.getAuthors().remove(author);
		
		this.bookService.save(book);
		
		model.addAttribute("book", book);
		model.addAttribute("authorsToAdd", authorsToAdd(bookId));
		
		return "redirect:/admin/editBook/" + bookId;
	}
	
	
	@PostMapping("/book/{bookId}/addReview")
	public String addReview(@PathVariable("bookId")Long bookId, @Valid @ModelAttribute("review")Review review, BindingResult bindingResult,  Model model, Principal principal){
		
		if(bindingResult.hasErrors()) {
			model.addAttribute("book", this.bookService.findBookById(bookId));
			return "book.html";
		}
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		
		String username = ((UserDetails)auth.getPrincipal()).getUsername();
        Credentials credentials = credentialsService.getCredentials(username);
        User user = credentials.getUser();
        
		Book book = this.bookService.findBookById(bookId);
		
		review.setBook(book);
		review.setUser(user);
		
		this.reviewService.saveReview(review);
		
		
		return "redirect:book/"+book.getId();
		
	}
	
	
	
	public List<Author> authorsToAdd(Long bookId){
		List<Author> authorsToAdd = new ArrayList<>();
		
		for(Author a: authorService.findAuthorsNotInBook(bookId)) {
			authorsToAdd.add(a);
		}
		
		return authorsToAdd;
	}
	
	
	

	
	
}
	
