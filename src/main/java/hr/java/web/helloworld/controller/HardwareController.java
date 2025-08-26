package hr.java.web.helloworld.controller;

import hr.java.web.helloworld.service.HardwareService;
import hr.java.web.helloworld.service.HardwareService.HardwareDTO;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hardware")
@AllArgsConstructor
@PreAuthorize("hasRole('USER')")
public class HardwareController {

    private final HardwareService hardwareService;

    @GetMapping
    public ResponseEntity<List<HardwareDTO>> getAll() {
        return ResponseEntity.ok(hardwareService.getAllHardware());
    }

    @GetMapping("/{code}")
    public ResponseEntity<HardwareDTO> getByCode(@PathVariable String code) {
        return hardwareService.getByCode(code)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RuntimeException("Hardware with code " + code + " not found"));
    }

    @PostMapping
    public ResponseEntity<HardwareDTO> save(@RequestBody HardwareDTO hardwareDTO) {
        try {
            HardwareDTO saved = hardwareService.save(hardwareDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/{code}")
    public ResponseEntity<HardwareDTO> update(@PathVariable String code, @RequestBody HardwareDTO hardwareDTO) {
        try {
            HardwareDTO updated = hardwareService.update(code, hardwareDTO);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        hardwareService.delete(code);
        return ResponseEntity.noContent().build();
    }
}