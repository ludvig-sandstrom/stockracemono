package com.akibac;

import exceptions.EmailAlreadyExistsException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.User;
import repository.UserRepository;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Path("/api/stockrace")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StockraceApiResource {

    @Inject
    UserRepository userRepository;

    @GET
    @Path("/users")
    public List<User> getUsers() {
        return userRepository.getUsers();
    }

    @GET
    @Path("/users/{id}")
    public Response getUSer(@PathParam("id") Long id) {
        Optional<User> user = userRepository.getUser(id);
        if(user.isPresent()) {
            return Response.ok(user.get()).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @DELETE
    @Path("/users/{id}")
    public Response removeUser(@PathParam("id") Long id) {
        userRepository.deleteUser(id);
        return Response.noContent().build();
    }

    @POST
    @Path("/users")
    public Response createUSer(User user) {
        try {
            User createdUser = userRepository.createUser(user);
            return Response.created(URI.create("/api/stockrace/users" + createdUser.getId())).entity(createdUser).build();
        } catch (EmailAlreadyExistsException eEx) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\": \"" + eEx.getMessage() + "\"}")
                    .build();
        } catch (RuntimeException rEx) {
            System.err.println("Unexpected internal server error: " + rEx.getMessage());
            rEx.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"message\": \"Unexpected Server Error\"}")
                    .build();
        }
    }

    @PUT
    @Path("/users/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response setUser(@PathParam("id") Long id, User user) {
        try {
            User updatedUser = userRepository.setUser(id, user);
            if(updatedUser != null) {
                return Response.ok(updatedUser).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error updating user: " + e.getMessage())
                    .build();
        }
    }
}
