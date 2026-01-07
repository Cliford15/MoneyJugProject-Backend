package com.gamit.MoneyJug.Services;

import com.gamit.MoneyJug.DTOs.DesignDTO;
import com.gamit.MoneyJug.Exception.BusinessException;
import com.gamit.MoneyJug.Exception.ResourceNotFoundException;
import com.gamit.MoneyJug.Models.Design;
import com.gamit.MoneyJug.Repositories.DesignRepository;
import com.gamit.MoneyJug.Requests.CreateDesignRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DesignService {

    private final DesignRepository designRepository;

    public DesignService(DesignRepository designRepository) {
        this.designRepository = designRepository;
    }

    // Create a new design
    public Design create(CreateDesignRequest req) {
        
        String fix = sanitizeFileName(req.getFix());
        String broken = sanitizeFileName(req.getBroken());

        validateFileName(fix, "Fix");
        validateFileName(broken, "Broken");

        Design d = new Design();
        d.setFix(fix);
        d.setBroken(broken);
        return designRepository.save(d);
    }

    // Find entity by ID
    public Design findEntityById(Long id) {
        return designRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Design not found: " + id));
    }

    // Convert entity to DTO
    public DesignDTO toDto(Design d) {
        DesignDTO dto = new DesignDTO();
        dto.setId(d.getId());
        dto.setFix(d.getFix());
        dto.setBroken(d.getBroken());
        return dto;
    }

    public DesignDTO findById(Long id) {
        return toDto(findEntityById(id));
    }

    public List<DesignDTO> findAll() {
        return designRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Update design optionally
    public DesignDTO update(Long id, CreateDesignRequest req) {
        Design design = findEntityById(id);
        if (req.getFix() != null && !req.getFix().isBlank()) {
            String fix = sanitizeFileName(req.getFix());
            validateFileName(fix, "Fix");
            design.setFix(fix);
        }
        if (req.getBroken() != null && !req.getBroken().isBlank()) {
            String broken = sanitizeFileName(req.getBroken());
            validateFileName(broken, "Broken");
            design.setBroken(broken);
        }

        Design updated = designRepository.save(design);
        return toDto(updated);
    }

    // Remove path parts and trim
    private String sanitizeFileName(String name) {
        if (name == null) return null;
        
        String base = new File(name).getName();
        return base.trim();
    }

    private void validateFileName(String name, String fieldName) {
        if (name == null || name.isBlank()) {
            throw new BusinessException(fieldName + " file name cannot be null or blank");
        }
        if (name.length() > 255) {
            throw new BusinessException(fieldName + " file name must be at most 255 characters");
        }
        if (!name.matches("^[A-Za-z0-9._\\-]+$")) {
            throw new BusinessException(fieldName + " file name contains invalid characters");
        }
    }

    // Delete design
    public void delete(Long id) {
        Design d = findEntityById(id);
        designRepository.delete(d);
    }
}