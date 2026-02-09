package com.example.inventory.service;

import com.example.inventory.model.Vendor;
import com.example.inventory.repository.VendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class VendorService {
    @Autowired
    private VendorRepository repo;

    public org.springframework.data.domain.Page<Vendor> findPaginated(int pageNo, int pageSize, String sortField,
            String sortDir, String keyword) {
        org.springframework.data.domain.Sort sort = sortDir
                .equalsIgnoreCase(org.springframework.data.domain.Sort.Direction.ASC.name())
                        ? org.springframework.data.domain.Sort.by(sortField).ascending()
                        : org.springframework.data.domain.Sort.by(sortField).descending();

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(pageNo - 1,
                pageSize, sort);

        if (keyword != null) {
            return repo.findAll(keyword, pageable);
        }
        return repo.findAll(pageable);
    }

    public List<Vendor> listAll() {
        return repo.findAll();
    }

    public void save(Vendor vendor) {
        repo.save(vendor);
    }

    public Vendor get(Long id) {
        return repo.findById(id).orElse(null);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
