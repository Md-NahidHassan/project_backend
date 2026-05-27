package EcoNexusBackend.service;

import EcoNexusBackend.model.Comment;
import EcoNexusBackend.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    public Comment addComment(Comment comment) {
        return commentRepository.save(comment);
    }

    public List<Comment> getComments(String type, Long id) {
        return commentRepository.findByResourceTypeAndResourceIdOrderByCreatedAtDesc(type, id);
    }

    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}
