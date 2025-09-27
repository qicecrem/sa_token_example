package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {


    public void save(User user);

    public User getByName(String username);

    public User getById(Long id);

    public List<User> list();
}
