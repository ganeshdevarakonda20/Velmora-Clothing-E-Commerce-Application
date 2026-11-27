package com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.dto.RoleResponseDto;
import com.ecommerce.dto.UserRequestDto;
import com.ecommerce.dto.UserResponseDto;
import com.ecommerce.entity.Address;
import com.ecommerce.entity.Role;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.UserAlreadyExistsException;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.repository.RoleRepository;
import com.ecommerce.repository.UserRepository;

@Service
@Transactional
public class UserService {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private AddressRepository addressRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	private UserResponseDto mapToResponseDto(User user) {
		UserResponseDto dto = new UserResponseDto();
		dto.setUserId(user.getUserId());
		dto.setName(user.getName());
		dto.setEmail(user.getEmail());
		dto.setPhone(user.getPhone());
		dto.setAddress(user.getAddress());
		
		if (user.getRole() != null) {
			RoleResponseDto roleDto = new RoleResponseDto();
			roleDto.setRoleId(user.getRole().getRoleId());
			roleDto.setRoleName(user.getRole().getRoleName());
			dto.setRole(roleDto);
		}
		return dto;
	}
	
	public UserResponseDto addUser(UserRequestDto dto) {
		if (userRepository.existsByEmail(dto.getEmail())) {
			throw new UserAlreadyExistsException("Email already in use : " + dto.getEmail());
		}
		
		Role role;
		if (dto.getRoleId() != null) {
			role = roleRepository.findById(dto.getRoleId())
					.orElseThrow(() -> new ResourceNotFoundException("Role Not Found With ID : " + dto.getRoleId()));
		} else {
			// Default to ROLE_CUSTOMER
			role = roleRepository.findByRoleName("ROLE_CUSTOMER");
			if (role == null) {
				role = roleRepository.findByRoleName("CUSTOMER");
			}
			if (role == null) {
				role = roleRepository.save(new Role("ROLE_CUSTOMER"));
			}
		}

		String fullAddress = dto.getAddress();
		if ((fullAddress == null || fullAddress.isBlank()) && (dto.getStreet() != null || dto.getCity() != null)) {
			StringBuilder sb = new StringBuilder();
			if (dto.getStreet() != null && !dto.getStreet().isBlank()) sb.append(dto.getStreet());
			if (dto.getCity() != null && !dto.getCity().isBlank()) sb.append(sb.length() > 0 ? ", " : "").append(dto.getCity());
			if (dto.getState() != null && !dto.getState().isBlank()) sb.append(sb.length() > 0 ? ", " : "").append(dto.getState());
			if (dto.getPincode() != null && !dto.getPincode().isBlank()) sb.append(" - ").append(dto.getPincode());
			fullAddress = sb.toString();
		}
		
		User user = new User();
		user.setName(dto.getName());
		user.setEmail(dto.getEmail());
		user.setPassword(passwordEncoder.encode(dto.getPassword() != null && !dto.getPassword().isBlank() ? dto.getPassword() : "Velmora@123"));
		user.setPhone(dto.getPhone() != null ? dto.getPhone() : "");
		user.setAddress(fullAddress != null ? fullAddress : "");
		user.setRole(role);
		
		User savedUser = userRepository.save(user);

		// Synchronize Address in the addresses table in MySQL
		if ((dto.getStreet() != null && !dto.getStreet().isBlank()) || (fullAddress != null && !fullAddress.isBlank())) {
			Address address = new Address();
			address.setUser(savedUser);
			address.setStreet(dto.getStreet() != null && !dto.getStreet().isBlank() ? dto.getStreet() : fullAddress);
			address.setCity(dto.getCity() != null ? dto.getCity() : "");
			address.setState(dto.getState() != null ? dto.getState() : "");
			address.setPincode(dto.getPincode() != null ? dto.getPincode() : "");
			addressRepository.save(address);
		}

		return mapToResponseDto(savedUser);
	}
	
	public UserResponseDto getUserById(int userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID : " + userId));
		return mapToResponseDto(user);
	}
	
	public UserResponseDto getUserByEmail(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email : " + email));
		return mapToResponseDto(user);
	}
	
	public List<UserResponseDto> getAllUsers() {
		List<User> users = userRepository.findAll();
		List<UserResponseDto> dtos = new ArrayList<>();
		for (User user : users) {
			dtos.add(mapToResponseDto(user));
		}
		return dtos;
	}
	
	public UserResponseDto updateUser(int userId, UserRequestDto dto) {
		User existingUser = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID : " + userId));
		
		if (dto.getRoleId() != null) {
			Role role = roleRepository.findById(dto.getRoleId())
					.orElseThrow(() -> new ResourceNotFoundException("Role not found with ID : " + dto.getRoleId()));
			existingUser.setRole(role);
		}
		
		if (dto.getName() != null && !dto.getName().isBlank()) {
			existingUser.setName(dto.getName());
		}
		if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
			existingUser.setEmail(dto.getEmail());
		}
		if (dto.getPhone() != null) {
			existingUser.setPhone(dto.getPhone().equals("None") ? "" : dto.getPhone());
		}
		
		String formattedAddress = dto.getAddress();
		if ((formattedAddress == null || formattedAddress.isBlank()) && (dto.getStreet() != null || dto.getCity() != null)) {
			StringBuilder sb = new StringBuilder();
			if (dto.getStreet() != null && !dto.getStreet().isBlank()) sb.append(dto.getStreet());
			if (dto.getCity() != null && !dto.getCity().isBlank()) sb.append(sb.length() > 0 ? ", " : "").append(dto.getCity());
			if (dto.getState() != null && !dto.getState().isBlank()) sb.append(sb.length() > 0 ? ", " : "").append(dto.getState());
			if (dto.getPincode() != null && !dto.getPincode().isBlank()) sb.append(" - ").append(dto.getPincode());
			formattedAddress = sb.toString();
		}
		
		if (formattedAddress != null) {
			existingUser.setAddress(formattedAddress.equals("None") ? "" : formattedAddress);
		}

		if (dto.getPassword() != null && !dto.getPassword().isBlank() 
				&& !dto.getPassword().equals("KEEP_EXISTING_PASSWORD") 
				&& !dto.getPassword().equals("Password@123") 
				&& !dto.getPassword().equals("Velmora@123")) {
			existingUser.setPassword(passwordEncoder.encode(dto.getPassword()));
		}
		
		User savedUser = userRepository.save(existingUser);

		// Synchronize Address in the addresses table in MySQL
		if (formattedAddress != null && (formattedAddress.equals("None") || formattedAddress.isBlank())) {
			addressRepository.deleteByUserUserId(userId);
		} else if ((dto.getStreet() != null && !dto.getStreet().isBlank()) || (formattedAddress != null && !formattedAddress.isBlank())) {
			Optional<Address> addrOpt = addressRepository.findFirstByUserUserId(userId);
			Address address = addrOpt.orElse(new Address());
			address.setUser(savedUser);
			address.setStreet(dto.getStreet() != null && !dto.getStreet().isBlank() ? dto.getStreet() : formattedAddress);
			address.setCity(dto.getCity() != null ? dto.getCity() : "");
			address.setState(dto.getState() != null ? dto.getState() : "");
			address.setPincode(dto.getPincode() != null ? dto.getPincode() : "");
			addressRepository.save(address);
		}

		return mapToResponseDto(savedUser);
	}
	
	public void deleteUser(int userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID : " + userId));
		addressRepository.deleteByUserUserId(userId);
		userRepository.delete(user);
	}
}
