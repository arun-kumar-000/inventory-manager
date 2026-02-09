package com.example.inventory;

import com.example.inventory.model.Product;
import com.example.inventory.model.Vendor;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.VendorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class VendorProductTest {

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    public void testProductWithVendorAndHsn() {
        // 1. Create and Save Vendor
        Vendor vendor = new Vendor();
        vendor.setName("Super Supplies Ltd");
        vendor.setMobile("9876543210");
        vendor.setCity("Mumbai");
        vendorRepository.save(vendor);

        assertNotNull(vendor.getId());

        // 2. Create Product with Vendor and HSN
        Product product = new Product();
        product.setName("Widget 2024");
        product.setHsnCode("8471");
        product.setVendor1(vendor);
        product.setPurchasePrice(100.0);
        product.setMrp(150.0);
        product.setActive(true);

        productRepository.save(product);

        // 3. Verify
        assertNotNull(product.getId());
        assertEquals("8471", product.getHsnCode());
        assertEquals("Super Supplies Ltd", product.getVendor1().getName());
        assertEquals(150.0, product.getMrp());

        // 4. Retrieve from DB
        Product retrieved = productRepository.findById(product.getId()).orElse(null);
        assertNotNull(retrieved);
        assertNotNull(retrieved.getVendor1());
        assertEquals(vendor.getId(), retrieved.getVendor1().getId());
    }
}
