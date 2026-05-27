package EcoNexusBackend.service;

import EcoNexusBackend.model.PublicResource;
import EcoNexusBackend.repository.PublicResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PublicResourceService {
    @Autowired
    private PublicResourceRepository repository;

    // Save or update a resource
    public PublicResource save(PublicResource resource) {
        return repository.save(resource);
    }

    // Retrieve ALL resources (Pending + Approved + Rejected) — for frontend & admin
    public List<PublicResource> getAll() {
        return repository.findAll();
    }

    // Retrieve all resources with 'Approved' status only
    public List<PublicResource> getAllApproved() {
        return repository.findByStatus("Approved");
    }

    // Retrieve all resources with 'Pending' status — for admin review
    public List<PublicResource> getAllPending() {
        return repository.findByStatus("Pending");
    }

    // Retrieve a single resource by its ID
    public PublicResource getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Delete a resource from the database
    public void delete(Long id) {
        repository.deleteById(id);
    }
}