package it.uniroma3.siw.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.User;

public interface ReviewRepository extends CrudRepository<Review, Long> {
	
	
	boolean existsByUserIdAndBookId(Long userId, Long bookId);
	
	
	//ritorna la lista di recensioni relativi al libro specificato
    List<Review> findAllByBookId(Long bookId);
	
}
