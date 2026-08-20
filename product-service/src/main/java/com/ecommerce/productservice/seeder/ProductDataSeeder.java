package com.ecommerce.productservice.seeder;

import com.ecommerce.productservice.model.Product;
import com.ecommerce.productservice.repository.ProductRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Component
public class ProductDataSeeder implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        long count = productRepository.count();
        if (count < 90) {
            System.out.println("📦 Product database has " + count + " items. Populating full catalog of 96 real products from products.json into MySQL...");
            try {
                productRepository.deleteAll();
                ObjectMapper mapper = new ObjectMapper();
                InputStream is = new ClassPathResource("products.json").getInputStream();
                List<Map<String, Object>> rawProducts = mapper.readValue(is, new TypeReference<List<Map<String, Object>>>() {});

                for (Map<String, Object> item : rawProducts) {
                    Product product = new Product();
                    product.setName((String) item.get("name"));
                    product.setDescription((String) item.get("description"));
                    product.setImageUrl((String) item.get("imageUrl"));
                    product.setCategory((String) item.get("category"));

                    Object priceObj = item.get("price");
                    if (priceObj instanceof Number) {
                        product.setPrice(((Number) priceObj).doubleValue());
                    } else if (priceObj != null) {
                        product.setPrice(Double.parseDouble(priceObj.toString()));
                    }

                    productRepository.save(product);
                }
                System.out.println("✅ Successfully populated " + rawProducts.size() + " products into MySQL database!");
            } catch (Exception e) {
                System.err.println("⚠️ Could not seed products from products.json: " + e.getMessage());
            }
        } else {
            System.out.println("✅ Product database already has " + count + " products. Catalog is fully populated!");
        }
    }
}
