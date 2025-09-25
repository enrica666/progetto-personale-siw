package it.uniroma3.siw.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import it.uniroma3.siw.model.Book;

public interface BookRepository extends CrudRepository<Book, Long> {
	
	@Query("SELECT DISTINCT b from Book b JOIN b.authors a WHERE (LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.surname) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND b.year= :year")
	List<Book> findByTitleOrAuthorAndYear(@Param("keyword")String keyword, @Param("year")Integer year);
	
	@Query("SELECT DISTINCT b from Book b JOIN b.authors a WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) or LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.surname) LIKE LOWER(CONCAT('%', :keyword, '%')) ")
	List<Book> findByTitleOrAuthor(@Param("keyword")String keyword);
	
	List<Book> findByYear(Integer year);
	
	List<Book> findByTitleContainingIgnoreCase(String title);
	
	public boolean existsByTitleAndYear(String title, int year);	
	
	@Query("SELECT b FROM Book b ORDER BY b.id DESC")
	List<Book> findLatestBooks(Pageable pageable);
	
	
	
}
