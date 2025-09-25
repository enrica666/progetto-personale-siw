package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.repository.BookRepository;
import jakarta.validation.Valid;

@Service
public class BookService {
	
	@Autowired
	private BookRepository bookRepository;
	
	public Book findBookById(Long id) {
		return bookRepository.findById(id).get();
		
	}
	
	public Iterable<Book> findAll(){
		return bookRepository.findAll();
	}

	
	public List<Book> searchBooks(String title, Integer year){
		//se è presente il titolo e l'anno
		if( (title!=null && !title.isBlank()) && year!=null ) {
			 return this.bookRepository.findByTitleOrAuthorAndYear(title, year);}
			else if(year!=null) {
				return this.bookRepository.findByYear(year);
			}else if(title!=null && !title.isBlank()) {
				return this.bookRepository.findByTitleOrAuthor(title);
			}else {
				return (List<Book>)this.bookRepository.findAll();
			}
	}
	
	public List<Book> findByTitleOrAuthor(String keyword){
		return bookRepository.findByTitleOrAuthor(keyword);
	}
	
	public List<Book> findBooksByName(String title){
		return bookRepository.findByTitleContainingIgnoreCase(title);
	}
	
	public boolean existsByTitleAndYear(String title, Integer year) {
		return bookRepository.existsByTitleAndYear(title, year);
	}

	public void save(@Valid Book book) {
		this.bookRepository.save(book);
		
	}

	public List<Book> findLatestBooks(){
		Pageable pageable = PageRequest.of(0, 10);
		
		return this.bookRepository.findLatestBooks(pageable);

	}
	
	public void deleteBook(Book book) {
		this.bookRepository.delete(book);
	}
}
