package com.warehouse.web;

import com.warehouse.model.CustomerOrder;
import com.warehouse.model.Pick;
import com.warehouse.repository.CustomerOrderRepository;
import com.warehouse.repository.PickRepository;
import com.warehouse.service.OrderService;
import java.util.LinkedHashMap;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
class OrderController {

    /** @param boxes how many boxes of each product */
    record NewOrder(String customer, LinkedHashMap<String, Integer> boxes) {}

    record OrderView(long id, String customer, CustomerOrder.State state) {

        static OrderView of(CustomerOrder order) {
            return new OrderView(order.getId(), order.getCustomer(), order.getState());
        }
    }

    record PickView(String product, String place, int boxes) {

        static PickView of(Pick pick) {
            return new PickView(
                    pick.getBatch().getProduct().getCode(),
                    pick.getBatch().getPlace(),
                    pick.getQuantity());
        }
    }

    private final OrderService service;
    private final CustomerOrderRepository orders;
    private final PickRepository picks;

    OrderController(OrderService service, CustomerOrderRepository orders, PickRepository picks) {
        this.service = service;
        this.orders = orders;
        this.picks = picks;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderView create(@RequestBody NewOrder request) {
        return OrderView.of(service.create(request.customer(), request.boxes()));
    }

    @GetMapping("/{id}")
    OrderView get(@PathVariable long id) {
        return OrderView.of(orders.findById(id).orElseThrow());
    }

    /** Where the boxes of an order come from. */
    @GetMapping("/{id}/picks")
    List<PickView> picks(@PathVariable long id) {
        return picks.findByLineCustomerOrderIdOrderById(id).stream().map(PickView::of).toList();
    }

    @PutMapping("/{id}/boxes/{product}")
    void change(@PathVariable long id, @PathVariable String product, @RequestParam int quantity) {
        service.changeQuantity(id, product, quantity);
    }

    @PostMapping("/{id}/cancel")
    void cancel(@PathVariable long id) {
        service.cancel(id);
    }

    @PostMapping("/{id}/ship")
    void ship(@PathVariable long id) {
        service.ship(id);
    }
}
