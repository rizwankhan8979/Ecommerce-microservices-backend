package paymentGateway.FeignClient;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ORDER-SERVICE")
public interface OrderClient {

    @PutMapping("/order/{id}/status")
    void updateOrderStatus(@PathVariable("id") Long orderId, @RequestParam("status") String status);

}
