package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Author;
import it.uniroma3.siw.repository.AuthorRepository;

@Service
public class AuthorService {
	
	@Autowired
	private AuthorRepository authorRepository;
	
	public Iterable<Author> findAll(){
		return authorRepository.findAll();
	}
	
	public Author getAuthorById(Long id) {
		return authorRepository.findById(id).get();
		
	}

	public void save(Author author) {
		this.authorRepository.save(author);
		
	}
	
	public Iterable<Author> findAuthorsNotInBook(Long bookId){
		return authorRepository.findAuthorsNotInBook(bookId);
		
	}

	public List<Author> findByNameOrSurname(String name) {
		return authorRepository.findByNameOrSurname(name);
		
	}
	
	
	

}
