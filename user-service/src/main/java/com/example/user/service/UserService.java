package com.example.user.service;

import com.example.user.entity.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {
    
    // 模拟数据库
    private static final Map<Long, User> userMap = new HashMap<>();
    
    static {
        userMap.put(1L, new User(1L, "zhangsan", "张三", 28, "技术部"));
        userMap.put(2L, new User(2L, "lisi", "李四", 32, "市场部"));
        userMap.put(3L, new User(3L, "wangwu", "王五", 25, "财务部"));
    }
    
    public User getUserById(Long id) {
        return userMap.get(id);
    }
    
    public List<User> getAllUsers() {
        return userMap.values().stream().toList();
    }
}
