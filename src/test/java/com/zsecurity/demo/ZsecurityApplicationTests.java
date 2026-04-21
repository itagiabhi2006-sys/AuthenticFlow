package com.zsecurity.demo;

import com.zsecurity.demo.controllers.UserController;
import com.zsecurity.demo.repositories.UserRepo;
import com.zsecurity.demo.services.JwtService;
import com.zsecurity.demo.services.Services;
import com.zsecurity.demo.services.UsersServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest
class ZsecurityApplicationTests {

	@Autowired
	JwtService jwtService;

	@Autowired
	UserRepo userRepo;

	@Autowired
	Services services;

	@Autowired
	UserController userController;




	void contextLoads(){}


}
