package com.example.claims.resource;

import com.example.claims.dto.ContactPatchRequest;
import com.example.claims.dto.Customer;
import com.example.claims.dto.CustomerCreateRequest;
import com.example.claims.dto.CustomerUpdateRequest;
import com.example.claims.dto.PageResult;
import com.example.claims.service.CustomerService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

@Path("/api/v1/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    private final CustomerService customerService;

    public CustomerResource(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GET
    public PageResult<Customer> list(@QueryParam("lastName") String lastName,
                                     @QueryParam("offset") @DefaultValue("0") int offset,
                                     @QueryParam("limit") @DefaultValue("25") int limit) {
        List<Customer> found = customerService.findAll(lastName);
        return PageResult.of(found, offset, limit);
    }

    @GET
    @Path("/{id}")
    public Customer getOne(@PathParam("id") String id) {
        return customerService.findById(id);
    }

    @POST
    public Response create(@Valid CustomerCreateRequest request) {
        Customer customer = customerService.create(request);
        return Response.created(URI.create("/api/v1/customers/" + customer.id()))
                .entity(customer)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Customer replace(@PathParam("id") String id, @Valid CustomerUpdateRequest request) {
        return customerService.replace(id, request);
    }

    @PATCH
    @Path("/{id}/contacts")
    public Customer patchContacts(@PathParam("id") String id, @Valid ContactPatchRequest request) {
        return customerService.patchContact(id, request);
    }
}
