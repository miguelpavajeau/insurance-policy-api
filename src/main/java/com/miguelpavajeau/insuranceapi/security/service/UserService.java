package com.miguelpavajeau.insuranceapi.security.service;

import com.miguelpavajeau.insuranceapi.model.User;
import com.miguelpavajeau.insuranceapi.security.dto.AuthenticatedUserDto;
import com.miguelpavajeau.insuranceapi.security.dto.RegistrationRequest;
import com.miguelpavajeau.insuranceapi.security.dto.RegistrationResponse;

/**
 * Created on Ağustos, 2020
 *
 * @author Faruk
 */
public interface UserService {

	User findByUsername(String username);

	RegistrationResponse registration(RegistrationRequest registrationRequest);

	AuthenticatedUserDto findAuthenticatedUserByUsername(String username);

}
