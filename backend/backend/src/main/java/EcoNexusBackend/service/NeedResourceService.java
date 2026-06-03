package EcoNexusBackend.service;

import EcoNexusBackend.model.NeedResourceRequest;
import EcoNexusBackend.repository.NeedResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NeedResourceService {

    @Autowired
    private NeedResourceRepository repository;

    // Create a new request (Automatically active)
    public NeedResourceRequest createRequest(NeedResourceRequest request) {
        request.setStatus("ACTIVE"); 
        return repository.save(request);
    }

    public List<NeedResourceRequest> getAllRequests() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<NeedResourceRequest> getRequestById(Long id) {
        return repository.findById(id);
    }

    public NeedResourceRequest updateRequest(Long id, NeedResourceRequest updatedReq) {
        return repository.findById(id).map(r -> {
            r.setRequestTitle(updatedReq.getRequestTitle());
            r.setDescription(updatedReq.getDescription());
            r.setCategory(updatedReq.getCategory());
            r.setUrgencyLevel(updatedReq.getUrgencyLevel());
            return repository.save(r);
        }).orElseThrow(() -> new RuntimeException("Request not found"));
    }

    public void deleteRequest(Long id) {
        repository.deleteById(id);
    }
}
