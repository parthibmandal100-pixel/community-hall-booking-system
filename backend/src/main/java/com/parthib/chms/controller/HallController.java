package com.parthib.chms.controller;

import com.parthib.chms.model.Hall;
import com.parthib.chms.repository.HallRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/halls")
@CrossOrigin(origins = "*")
public class HallController {
    private final HallRepository hallRepository;

    public HallController(HallRepository hallRepository) { this.hallRepository = hallRepository; }

    @GetMapping
    public List<Hall> getAll() { return hallRepository.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Hall create(@Valid @RequestBody Hall hall) {
        hall.setId(null);
        return hallRepository.save(hall);
    }

    @PutMapping("/{id}")
    public Hall update(@PathVariable Long id, @Valid @RequestBody Hall input) {
        Hall hall = hallRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hall not found"));
        hall.setName(input.getName());
        hall.setLocation(input.getLocation());
        hall.setCapacity(input.getCapacity());
        hall.setPricePerHour(input.getPricePerHour());
        hall.setDescription(input.getDescription());
        hall.setActive(input.isActive());
        return hallRepository.save(hall);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        if (!hallRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hall not found");
        if (hallRepository.findById(id).orElseThrow().isActive()) {
            Hall hall = hallRepository.findById(id).orElseThrow();
            hall.setActive(false); // soft delete keeps booking history valid
            hallRepository.save(hall);
        }
    }
}
