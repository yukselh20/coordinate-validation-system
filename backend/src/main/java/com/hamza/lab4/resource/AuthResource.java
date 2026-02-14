package com.hamza.lab4.resource;

import com.hamza.lab4.model.User;
import com.hamza.lab4.service.AuthService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private AuthService authService;

    @POST
    @Path("/register")
    public Response register(User credentials) {
        try {
            authService.register(credentials.getUsername(), credentials.getPasswordHash());
            return Response.ok(Map.of("message", "User registered successfully")).build();
        } catch (com.hamza.lab4.exception.UserAlreadyExistsException e) {
            return Response.status(Response.Status.CONFLICT).entity(Map.of("error", e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", "Registration failed")).build();
        }
    }

    @POST
    @Path("/login")
    public Response login(User credentials) {
        User user = authService.login(credentials.getUsername(), credentials.getPasswordHash());
        if (user != null) {
            String token = authService.generateToken(user);
            return Response.ok(Map.of("token", token, "username", user.getUsername())).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).entity(Map.of("error", "Invalid credentials")).build();
    }
}
