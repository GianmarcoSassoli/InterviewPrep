package com.warehouse.service;

import com.warehouse.model.CustomerOrder;
import com.warehouse.model.CustomerOrder.State;
import com.warehouse.model.OrderLine;
import com.warehouse.model.Product;
import com.warehouse.repository.CustomerOrderRepository;
import com.warehouse.repository.OrderLineRepository;
import com.warehouse.repository.ProductRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The orders of the shops. */
@Service
@Transactional
public class OrderService {

    private final CustomerOrderRepository orders;
    private final OrderLineRepository lines;
    private final ProductRepository products;
    private final StockService stock;
    private final PickingService picking;

    public OrderService(
            CustomerOrderRepository orders,
            OrderLineRepository lines,
            ProductRepository products,
            StockService stock,
            PickingService picking) {
        this.orders = orders;
        this.lines = lines;
        this.products = products;
        this.stock = stock;
        this.picking = picking;
    }

    /** @param boxes how many boxes of each product */
    @Transactional(noRollbackFor = ConflictException.class)
    public CustomerOrder create(String customer, Map<String, Integer> boxes) {
        stock.lock(boxes.keySet());
        CustomerOrder order = orders.save(new CustomerOrder(customer));
        boxes.forEach((code, quantity) -> {
            checkPositive(quantity);
            Product product = products.findById(code).orElseThrow();
            OrderLine line = lines.save(new OrderLine(order, product, quantity));
            picking.pick(line, quantity);
        });
        return order;
    }

    /** The shop wants more or fewer boxes of a product. */
    public void changeQuantity(long orderId, String code, int quantity) {
        checkPositive(quantity);
        stock.lock(List.of(code));
        openOrder(orderId);
        OrderLine line = lines.findByCustomerOrderIdAndProductCode(orderId, code).orElseThrow();
        int more = quantity - line.getQuantity();
        if (more > 0) {
            picking.pick(line, more);
        } else if (more < 0) {
            picking.putBack(line, -more);
        }
        line.setQuantity(quantity);
    }

    public void cancel(long orderId) {
        List<OrderLine> all = lines.findByCustomerOrderIdOrderById(orderId);
        stock.lock(all.stream().map(line -> line.getProduct().getCode()).toList());
        CustomerOrder order = openOrder(orderId);
        for (OrderLine line : all) {
            picking.putBack(line, line.getQuantity());
        }
        order.setState(State.CANCELLED);
    }

    public void ship(long orderId) {
        openOrder(orderId).setState(State.SHIPPED);
    }

    private CustomerOrder openOrder(long orderId) {
        CustomerOrder order = orders.findById(orderId).orElseThrow();
        if (order.getState() != State.OPEN) {
            throw new ConflictException("This order is " + order.getState());
        }
        return order;
    }

    private static void checkPositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("An order needs at least one box");
        }
    }
}
