package com.example.order.service;

import com.example.order.entity.Order;
import com.example.order.dto.UserDTO;
import com.example.order.feign.UserFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final UserFeignClient userFeignClient;
    
    // 模拟数据库
    private static final List<Order> orders = new ArrayList<>();
    
    static {
        orders.add(new Order(1L, "ORDER001", 1L, null, 2999.0, "已完成"));
        orders.add(new Order(2L, "ORDER002", 2L, null, 1599.0, "处理中"));
        orders.add(new Order(3L, "ORDER003", 1L, null, 3999.0, "已发货"));
    }
    
    public List<Order> getAllOrders() {
        // 通过Feign调用用户服务获取用户名
        for (Order order : orders) {
            if (order.getUserName() == null) {
                try {
                    UserDTO user = userFeignClient.getUserById(order.getUserId());
                    if (user != null) {
                        order.setUserName(user.getRealName());
                    }
                } catch (Exception e) {
                    order.setUserName("获取失败");
                }
            }
        }
        return orders;
    }
    
    public Order getOrderById(Long id) {
        return orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
