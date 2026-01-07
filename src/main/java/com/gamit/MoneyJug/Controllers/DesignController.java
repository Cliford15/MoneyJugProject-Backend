package com.gamit.MoneyJug.Controllers;

import com.gamit.MoneyJug.DTOs.DesignDTO;
import com.gamit.MoneyJug.Requests.CreateDesignRequest;
import com.gamit.MoneyJug.Services.DesignService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/designs")
@CrossOrigin("*")
public class DesignController {

    private final DesignService designService;

    public DesignController(DesignService designService) {
        this.designService = designService;
    }

    @GetMapping
    public List<DesignDTO> all() {
        return designService.findAll();
    }

    @GetMapping("/{id}")
    public DesignDTO get(@PathVariable Long id) {
        return designService.findById(id);
    }

    @PostMapping
    public ResponseEntity<DesignDTO> create(@Valid @RequestBody CreateDesignRequest req) {
        DesignDTO createdDesign = designService.toDto(designService.create(req));
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdDesign.getId())
                .toUri();
        return ResponseEntity.created(location).body(createdDesign);
    }

    @PutMapping("/{id}")
    public DesignDTO update(@PathVariable Long id, @Valid @RequestBody CreateDesignRequest req) {
        return designService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        designService.delete(id);
        return ResponseEntity.noContent().build();
    }
}