package it.uniroma3.siw.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import it.uniroma3.siw.model.Author;

public interface AuthorRepository extends CrudRepository<Author, Long> {
	
	
	@Query(value = "SELECT * FROM author a WHERE a.id NOT IN(SELECT authors_id FROM book_authors WHERE book_id= :bookId )", nativeQuery=true)
	public Iterable<Author> findAuthorsNotInBook(@Param("bookId")Long id);

	@Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword ,'%')) OR LOWER(a.surname) LIKE LOWER(CONCAT('%', :keyword, '%'))")
	public List<Author> findByNameOrSurname(@Param("keyword")String name);
}
