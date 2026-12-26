package pl.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.library.domain.Copy;
import pl.library.repository.CopyRepository;

import java.util.List;

/** Service Layer: read-only queries about copies, used by the borrowing wizard. */
@Service
@Transactional(readOnly = true)
public class CopyService {

    private final CopyRepository copies;

    public CopyService(CopyRepository copies) {
        this.copies = copies;
    }

    public List<CopyOption> listAvailable() {
        return copies.findAllAvailable().stream().map(CopyService::toOption).toList();
    }

    public CopyOption getCopy(Long copyId) {
        return copies.findById(copyId)
                .map(CopyService::toOption)
                .orElseThrow(() -> new NotFoundException("Copy not found: " + copyId));
    }

    private static CopyOption toOption(Copy copy) {
        return new CopyOption(copy.getId(), copy.getBook().getTitle(), copy.getInventoryCode());
    }
}