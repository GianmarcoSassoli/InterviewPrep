package com.store.service;

import com.store.dto.ProductView;
import com.store.error.NotFoundException;
import com.store.model.Product;
import com.store.model.PurchaseLine;
import com.store.model.Stock;
import com.store.repository.ProductRepository;
import com.store.repository.PurchaseRepository;
import com.store.repository.StockRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CatalogueService {

    private static final Logger log = LoggerFactory.getLogger(CatalogueService.class);
    private static final int BEST_SELLERS = 3;

    private final ProductRepository products;
    private final StockRepository stocks;
    private final PurchaseRepository purchases;
    private final BestSellers bestSellers;

    public CatalogueService(
            ProductRepository products,
            StockRepository stocks,
            PurchaseRepository purchases,
            BestSellers bestSellers) {
        this.products = products;
        this.stocks = stocks;
        this.purchases = purchases;
        this.bestSellers = bestSellers;
    }

    public List<ProductView> products() {
        return products.findAllByOrderByNameAsc().stream().map(this::view).toList();
    }

    public List<ProductView> bestSellers() {
        Map<Long, Integer> pieces = purchases.findAll().stream()
                .flatMap(purchase -> purchase.getLines().stream())
                .collect(Collectors.groupingBy(
                        line -> line.getProduct().getId(), Collectors.summingInt(PurchaseLine::getQuantity)));
        return bestSellers.top(pieces, BEST_SELLERS).stream().map(this::find).map(this::view).toList();
    }

    public ProductView changePrice(Long productId, int price) {
        Product product = find(productId);
        log.info("{}: from {} to {} cents", product.getName(), product.getPrice(), price);
        product.setPrice(price);
        return view(product);
    }

    private ProductView view(Product product) {
        int available = stocks.findByProductIdOrderByWarehouseDistanceAsc(product.getId()).stream()
                .mapToInt(Stock::getQuantity)
                .sum();
        return new ProductView(product.getId(), product.getName(), product.getPrice(), available);
    }

    private Product find(Long productId) {
        return products.findById(productId).orElseThrow(() -> new NotFoundException("Product", productId));
    }
}
