package repository;

import model.JobPosting;
import java.util.List;
import java.util.Optional;

// defines persistence operations for industry job postings
public interface PostingRepository {
    List<JobPosting> findAll();
    Optional<JobPosting> findById(int id);
    JobPosting save(JobPosting posting);
    boolean deleteById(int id);
    int count();
}
