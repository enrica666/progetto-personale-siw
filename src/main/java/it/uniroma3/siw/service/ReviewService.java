package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.repository.ReviewRepository;

@Service
public class ReviewService {
	
	@Autowired
	ReviewRepository reviewRepository;
	
	public Review getReviewById(Long Id) {
		return reviewRepository.findById(Id).get();
	}
	
	public boolean hasUserReviewedBook(Long userId, Long bookId) {
	    return reviewRepository.existsByUserIdAndBookId(userId, bookId);
	}
	
	public List<Review> findAllByBookId(Long bookId){
		return reviewRepository.findAllByBookId(bookId);
	}
	
	public void saveReview(Review review) {
		this.reviewRepository.save(review);
	}

}
