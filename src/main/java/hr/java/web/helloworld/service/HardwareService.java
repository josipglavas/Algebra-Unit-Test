package hr.java.web.helloworld.service;

import hr.java.web.helloworld.domain.Hardware;
import hr.java.web.helloworld.repository.HardwareRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class HardwareService {

    private final HardwareRepository hardwareRepository;

    @Data
    public static class HardwareDTO {
        private Long id;
        private String code;
        private String name;
        private String description;
        private Double price;
    }

    private HardwareDTO toDto(Hardware h){
        HardwareDTO dto = new HardwareDTO();
        dto.setId(h.getId());
        dto.setCode(h.getCode());
        dto.setName(h.getName());
        dto.setDescription(h.getDescription());
        dto.setPrice(h.getPrice());
        return dto;
    }

    private Hardware toEntity(HardwareDTO d){
        Hardware h = new Hardware();
        h.setId(d.getId());
        h.setCode(d.getCode());
        h.setName(d.getName());
        h.setDescription(d.getDescription());
        h.setPrice(d.getPrice());
        return h;
    }

    public List<HardwareDTO> getAllHardware() {
        return hardwareRepository.findAll().stream().map(this::toDto).toList();
    }

    public Optional<HardwareDTO> getByCode(String code) {
        return hardwareRepository.findByCode(code).map(this::toDto);
    }

    public HardwareDTO save(HardwareDTO hardwareDTO) {
        if (hardwareRepository.existsByCode(hardwareDTO.getCode())) {
            throw new RuntimeException("Hardware with code " + hardwareDTO.getCode() + " already exists");
        }
        Hardware saved = hardwareRepository.save(toEntity(hardwareDTO));
        return toDto(saved);
    }

    public HardwareDTO update(String code, HardwareDTO hardwareDTO) {
        Hardware existing = hardwareRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Hardware with code " + code + " not found"));
        existing.setName(hardwareDTO.getName());
        existing.setDescription(hardwareDTO.getDescription());
        existing.setPrice(hardwareDTO.getPrice());
        Hardware updated = hardwareRepository.save(existing);
        return toDto(updated);
    }

    public void delete(String code) {
        Hardware existing = hardwareRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Hardware with code " + code + " not found"));
        hardwareRepository.delete(existing);
    }
}